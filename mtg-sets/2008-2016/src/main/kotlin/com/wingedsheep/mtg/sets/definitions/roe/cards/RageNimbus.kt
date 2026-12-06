package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Rage Nimbus — Rise of the Eldrazi #160 (canonical printing)
 * {2}{R} · Creature — Elemental · 5/3
 *
 * Defender, flying
 * {1}{R}: Target creature attacks this turn if able.
 */
val RageNimbus = card("Rage Nimbus") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 5
    toughness = 3
    oracleText = "Defender, flying\n{1}{R}: Target creature attacks this turn if able."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.MarkMustAttackThisTurn(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "160"
        artist = "Vincent Proce"
        flavorText = "The settlement knew there was something strange about the cloud when the old priest " +
            "Mandli suddenly grabbed an axe and ran screaming into the hills."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c213b45-d86b-4ced-9ab9-44cd84ad94a4.jpg?1783941971"
        ruling(
            "2010-06-15",
            "If, during its controller's declare attackers step, a creature affected by Rage Nimbus's activated " +
                "ability is tapped, is affected by a spell or ability that says it can't attack, or is affected by " +
                "\"summoning sickness,\" then that creature doesn't attack. If there's a cost associated with having " +
                "that creature attack, its controller isn't forced to pay that cost, so the creature doesn't have to " +
                "attack in that case either."
        )
    }
}
