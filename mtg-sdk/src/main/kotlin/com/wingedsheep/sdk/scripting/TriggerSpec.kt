package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.Serializable

/**
 * Bundles an [EventPattern] with a [TriggerBinding] to fully specify when a triggered ability fires.
 *
 * Cards never build one directly: `trigger = Triggers.self.enters()` — a subject and a verb from
 * [com.wingedsheep.sdk.dsl.Triggers] — produces it, and the subject fixes the binding.
 */
@Serializable
data class TriggerSpec(
    val event: EventPattern,
    val binding: TriggerBinding = TriggerBinding.SELF
) : TextReplaceable<TriggerSpec> {
    override fun applyTextReplacement(replacer: TextReplacer): TriggerSpec {
        val newEvent = event.applyTextReplacement(replacer)
        return if (newEvent !== event) copy(event = newEvent) else this
    }
}
