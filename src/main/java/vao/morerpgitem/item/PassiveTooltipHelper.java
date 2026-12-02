package vao.morerpgitem.item;

import org.jetbrains.annotations.Nullable;

/**
 * Provides the passive translation key for items whose collapsible passive tooltip
 * is rendered after Spell Engine's spell lines on the client.
 */
public final class PassiveTooltipHelper {
	public interface Provider {
		@Nullable
		String getPassiveTranslationKey();
	}

	private PassiveTooltipHelper() {
	}
}
