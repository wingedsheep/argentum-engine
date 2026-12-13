package com.wingedsheep.mtg.sets.definitions.ltr.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Bewitching Leechcraft
 * {1}{U}
 * Enchantment — Aura
 *
 * Enchant creature
 * When this Aura enters, tap enchanted creature.
 * Enchanted creature has "If this creature would untap during your untap step,
 * remove a +1/+1 counter from it instead. If you do, untap it." (Otherwise, it
 * doesn't untap.)
 *
 * Modeled with [AbilityFlag.REMOVE_COUNTER_TO_UNTAP], a granted untap-step
 * replacement (CR 614, applied during the untap step CR 502): during the
 * enchanted creature's controller's untap step the engine tries to remove a
 * +1/+1 counter; the creature untaps only if a counter was removed, otherwise it
 * stays tapped. Granted via projection (a [GrantStaticAbility] on the Aura) so
 * it disappears when the Aura leaves play.
 */
val BewitchingLeechcraft = card("Bewitching Leechcraft") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nWhen this Aura enters, tap enchanted creature.\nEnchanted creature has \"If this creature would untap during your untap step, remove a +1/+1 counter from it instead. If you do, untap it.\" (Otherwise, it doesn't untap.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Tap(EffectTarget.EnchantedCreature)
    }

    staticAbility {
        // Quoted on the card ("has …"), so the creature has this ability: not just a stated quality.
        ability = GrantStaticAbility(
            GrantKeyword(AbilityFlag.REMOVE_COUNTER_TO_UNTAP.name, GroupFilter.source()),
            filter = Filters.EnchantedCreature,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Wei Guan"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b612452e-b8a8-4a5a-82a8-01fd463cfc77.jpg?1686968013"
    }
}
