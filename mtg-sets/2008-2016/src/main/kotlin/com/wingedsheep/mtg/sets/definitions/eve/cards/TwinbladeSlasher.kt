package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Twinblade Slasher
 * {G}
 * Creature — Elf Warrior
 * 1/1
 * Wither
 * {1}{G}: This creature gets +2/+2 until end of turn. Activate only once each turn.
 */
val TwinbladeSlasher = card("Twinblade Slasher") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 1
    toughness = 1
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "{1}{G}: This creature gets +2/+2 until end of turn. Activate only once each turn."

    keywords(Keyword.WITHER)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        description = "{1}{G}: This creature gets +2/+2 until end of turn. Activate only once each turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Trevor Hairsine"
        flavorText = "Righteous anger hones a humble soul."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0092d7a0-bd00-45e5-a052-c0a9d970bc2e.jpg"
    }
}
