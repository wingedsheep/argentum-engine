package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mortician Beetle — Rise of the Eldrazi #117
 * {B} · Creature — Insect · 1/1
 *
 * Whenever a player sacrifices a creature, you may put a +1/+1 counter on this creature.
 *
 * Per-creature sacrifice trigger watching every player (`Triggers.anyPlayer.sacrifices`, the
 * Mayhem Devil shape): two creatures sacrificed at once trigger it twice. Sacrifices made to pay a
 * cost emit the same event, so the trigger resolves before the spell or ability they paid for.
 */
val MorticianBeetle = card("Mortician Beetle") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "Whenever a player sacrifices a creature, you may put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.anyPlayer.sacrifices(GameObjectFilter.Creature)
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        description = "Whenever a player sacrifices a creature, you may put a +1/+1 counter on this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Lars Grant-West"
        flavorText = "To the soldier, war is famine; to the scavenger, a feast."
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a19ee3e4-5f76-4c28-bee6-f1c063ec0cb3.jpg?1783941983"
        ruling("2017-03-14", "Mortician Beetle's ability triggers whenever any player, including you, sacrifices a creature because some other spell, ability, or cost instructed the player to do so. Mortician Beetle itself doesn't allow you to sacrifice any creatures.")
        ruling("2017-03-14", "If a creature is sacrificed as a cost to cast a spell or activate an ability, Mortician Beetle's ability resolves before that spell or ability.")
    }
}
