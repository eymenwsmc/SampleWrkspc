/*
 * Copyright (c) 2024 lax1dude. All Rights Reserved.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * 
 */

package net.lax1dude.eaglercraft.profile;

public class CustomCape {

	public final String name;
	public final byte[] texture;

	private String resourceLocation;
	private EaglerSkinTexture glTex;

	private static int texId = 0;

	public CustomCape(String name, byte[] texture) {
		this.name = name;
		this.texture = texture;
		this.resourceLocation = null;
		this.glTex = null;
	}
	
	public void load() {
		if(resourceLocation == null) {
			resourceLocation = "eagler:capes/custom/tex_" + texId++;
			// Convert packed 23x17 RGB cape into 32x32 RGBA texture and upload
			byte[] pixels32x32 = new byte[32 * 32 * 4];
			SkinConverter.convertCape23x17RGBto32x32RGBA(this.texture, pixels32x32);
			// Normalize layout to 1.8: ensure back slice at U 1..11 and front at U 12..22
			normalizeCape32x32InPlace(pixels32x32);
			glTex = new EaglerSkinTexture(pixels32x32, 32, 32);
		}
	}
	
	public String getResource() {
		return resourceLocation;
	}
	
	public void delete() {
		if(resourceLocation != null) {
			if (glTex != null) {
				// No explicit unload API; let GC clean; we can overwrite if reloaded later
				glTex = null;
			}
			resourceLocation = null;
		}
	}

	/** Normalize a 32x32 RGBA cape to 1.8 layout in-place.
	 *  Ensures back slice (U 1..11, V 1..17) is populated; if content is only in the front slice
	 *  (U 12..22, V 1..17), swap halves. If front is empty but back present, copy back -> front. */
	private static void normalizeCape32x32InPlace(byte[] px) {
		final int areaOpaque = 11 * 17 * 255;
		int backSum = opacitySum(px, 1, 1, 11, 17);
		int frontSum = opacitySum(px, 12, 1, 11, 17);
		boolean backEmpty = backSum < (int)(areaOpaque * 0.05f);
		boolean frontEmpty = frontSum < (int)(areaOpaque * 0.05f);
		if (backEmpty && !frontEmpty) {
			// swap back and front regions
			swapSlices(px, 1, 12, 1, 11, 17);
			// recompute front
			frontSum = opacitySum(px, 12, 1, 11, 17);
			frontEmpty = frontSum < (int)(areaOpaque * 0.05f);
		}
		if (frontEmpty && !backEmpty) {
			// copy back to front so inner face is not empty
			copySlice(px, 1, 12, 1, 11, 17);
		}
	}

	private static int opacitySum(byte[] px, int x0, int y0, int w, int h) {
		int s = 0;
		for (int y = y0; y < y0 + h; ++y) {
			for (int x = x0; x < x0 + w; ++x) {
				int i = (y * 32 + x) << 2; // A,R,G,B
				s += (px[i] & 0xFF);
			}
		}
		return s;
	}

	private static void copySlice(byte[] px, int srcX, int dstX, int y0, int w, int h) {
		for (int y = y0; y < y0 + h; ++y) {
			int row = y * 32;
			int src = ((row + srcX) << 2);
			int dst = ((row + dstX) << 2);
			System.arraycopy(px, src, px, dst, w * 4);
		}
	}

	private static void swapSlices(byte[] px, int xA, int xB, int y0, int w, int h) {
		byte[] tmp = new byte[w * 4];
		for (int y = y0; y < y0 + h; ++y) {
			int row = y * 32;
			int offA = ((row + xA) << 2);
			int offB = ((row + xB) << 2);
			System.arraycopy(px, offA, tmp, 0, w * 4);
			System.arraycopy(px, offB, px, offA, w * 4);
			System.arraycopy(tmp, 0, px, offB, w * 4);
		}
	}

}