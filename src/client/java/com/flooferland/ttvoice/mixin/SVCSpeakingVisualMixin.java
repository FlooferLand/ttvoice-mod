package com.flooferland.ttvoice.mixin;

import com.flooferland.ttvoice.VcPlugin;
import com.flooferland.ttvoice.data.ModState;
import com.flooferland.ttvoice.speech.SpeechUtil;
import de.maxhenkel.voicechat.voice.client.RenderEvents;
/*? if >1.21.10 */ //import net.minecraft.resources.ResourceLocation;
/*? if <1.21.10 */ import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <26 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}

@Mixin(RenderEvents.class)
public class SVCSpeakingVisualMixin {
	@Inject(method = "onRenderHUD", at = @At(value = "HEAD"))
	//? if >=26.4 {
	/*public void ttvoice$forceMicIcon(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
	*///?} elif >=26 {
	/*public void ttvoice$forceMicIcon(GuiGraphicsExtractor guiGraphics, float _d, CallbackInfo ci) {
	*///?} else {
	public void ttvoice$forceMicIcon(GuiGraphics guiGraphics, float _d, CallbackInfo ci) {
	//?}
		var api = VcPlugin.Companion.getApi();
		if (api == null) return;
		boolean hideIcons = api.getClientConfig().getBoolean("hideIcons", false);
		boolean canSpeak = VcPlugin.Companion.getConnected() && !VcPlugin.Companion.getMuted() && ModState.config.getGeneral().getRouteThroughVoiceChat();

		var accessor = ((RenderEventsAccessor) (Object) this);
		if (accessor.callShouldShowIcons() && !hideIcons && canSpeak) {
			if (SpeechUtil.INSTANCE.isSpeaking() && !SpeechUtil.INSTANCE.isTestingArmed()) {
				accessor.callRenderIcon(guiGraphics, RenderEventsAccessor.getSpeakerIcon());
			}
		}
	}
}

@Mixin(RenderEvents.class)
interface RenderEventsAccessor {
	@Invoker(value = "shouldShowIcons", remap = false)
	boolean callShouldShowIcons();

	//? if >=26 {
	/*@Invoker("renderIcon")
	void callRenderIcon(GuiGraphicsExtractor guiGraphics, ResourceLocation texture);
	*///?} elif >1.21.10 {
	/*@Invoker("renderIcon")
	void callRenderIcon(GuiGraphics guiGraphics, ResourceLocation texture);
	*///?} else {
	@Invoker("renderIcon")
	void callRenderIcon(GuiGraphics guiGraphics, ResourceLocation texture);
	//? }

	@Accessor("MICROPHONE_ICON")
	static ResourceLocation getSpeakerIcon() { return null; }
}
