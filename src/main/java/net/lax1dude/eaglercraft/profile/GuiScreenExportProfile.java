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

import java.io.IOException;

import net.lax1dude.eaglercraft.EagRuntime;
import net.lax1dude.eaglercraft.GuiScreenGenericErrorMessage;
import net.minecraft.src.GuiButton;
import net.minecraft.src.GuiScreen;
import net.minecraft.src.StringTranslate;

public class GuiScreenExportProfile extends GuiScreen {

	private GuiScreen back;

	private GuiButton exportProfile;
	private boolean doExportProfile = true;
	private GuiButton exportSettings;
	private boolean doExportSettings = true;
	private GuiButton exportServers;
	private boolean doExportServers = true;
	private GuiButton exportResourcePacks;
	private boolean doExportResourcePacks = false;
	private StringTranslate st = StringTranslate.getInstance();
	public GuiScreenExportProfile(GuiScreen back) {
		this.back = back;
	}

	public void initGui() {
		this.controlList.add(exportProfile = new GuiButton(2, this.width / 2 - 100, this.height / 4, st.translateKey("settingsBackup.export.option.profile") + " " + st.translateKey(doExportProfile ? "gui.yes" : "gui.no")));
		this.controlList.add(exportSettings = new GuiButton(3, this.width / 2 - 100, this.height / 4 + 25, st.translateKey("settingsBackup.export.option.settings") + " " + st.translateKey(doExportSettings ? "gui.yes" : "gui.no")));
		this.controlList.add(exportServers = new GuiButton(4, this.width / 2 - 100, this.height / 4 + 50, st.translateKey("settingsBackup.export.option.servers") + " " + st.translateKey(doExportServers ? "gui.yes" : "gui.no")));
		this.controlList.add(exportResourcePacks = new GuiButton(5, this.width / 2 - 100, this.height / 4 + 75, st.translateKey("settingsBackup.export.option.resourcePacks") + " " + st.translateKey(doExportResourcePacks ? "gui.yes" : "gui.no")));
		exportResourcePacks.enabled = EaglerFolderResourcePack.isSupported();
		this.controlList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 115, st.translateKey("settingsBackup.export.option.export")));
		this.controlList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 140, st.translateKey("gui.cancel")));
	}

	protected void actionPerformed(GuiButton par1GuiButton) {
		if(par1GuiButton.id == 0) {
			if(!doExportProfile && !doExportSettings && !doExportServers && !doExportResourcePacks) {
				mc.displayGuiScreen(back);
			}else {
				mc.loadingScreen.eaglerShow(st.translateKey("settingsBackup.exporting.1"), st.translateKey("settingsBackup.exporting.2"));
				try {
					ProfileExporter.exportProfileAndSettings(doExportProfile, doExportSettings, doExportServers, doExportResourcePacks);
					mc.displayGuiScreen(back);
				} catch (IOException e) {
					EagRuntime.debugPrintStackTrace(e);
					mc.displayGuiScreen(new GuiScreenGenericErrorMessage("settingsBackup.exporting.failed.1", "settingsBackup.exporting.failed.2", back));
				}
			}
		}else if(par1GuiButton.id == 1) {
			mc.displayGuiScreen(back);
		}else if(par1GuiButton.id == 2) {
			doExportProfile = !doExportProfile;
			exportProfile.displayString = st.translateKey("settingsBackup.export.option.profile") + " " + st.translateKey(doExportProfile ? "gui.yes" : "gui.no");
		}else if(par1GuiButton.id == 3) {
			doExportSettings = !doExportSettings;
			exportSettings.displayString = st.translateKey("settingsBackup.export.option.settings") + " " + st.translateKey(doExportSettings ? "gui.yes" : "gui.no");
		}else if(par1GuiButton.id == 4) {
			doExportServers = !doExportServers;
			exportServers.displayString = st.translateKey("settingsBackup.export.option.servers") + " " + st.translateKey(doExportServers ? "gui.yes" : "gui.no");
		}else if(par1GuiButton.id == 5) {
			doExportResourcePacks = !doExportResourcePacks;
			exportResourcePacks.displayString = st.translateKey("settingsBackup.export.option.resourcePacks") + " " + st.translateKey(doExportResourcePacks ? "gui.yes" : "gui.no");
		}
	}

	public void drawScreen(int par1, int par2, float par3) {
		this.drawDefaultBackground();
		this.drawCenteredString(this.fontRenderer, st.translateKey("settingsBackup.export.title"), this.width / 2, this.height / 4 - 25, 16777215);
		super.drawScreen(par1, par2, par3);
	}
}