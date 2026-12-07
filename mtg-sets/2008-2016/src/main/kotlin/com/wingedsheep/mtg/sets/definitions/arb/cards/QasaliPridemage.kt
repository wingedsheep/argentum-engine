package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Qasali Pridemage — Alara Reborn #75 (canonical printing)
 * {G}{W} · Creature — Cat Wizard · 2/2
 *
 * Exalted
 * {1}, Sacrifice this creature: Destroy target artifact or enchantment.
 */
val QasaliPridemage = card("Qasali Pridemage") {
    manaCost = "{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Cat Wizard"
    power = 2
    toughness = 2
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)\n" +
        "{1}, Sacrifice this creature: Destroy target artifact or enchantment."

    keywords(Keyword.EXALTED)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf)
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Destroy(permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Chris Rahn"
        flavorText = "An elder in one pride, of the Sigiled caste in another."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75256550-bbe0-499d-909e-af10691749c2.jpg?1792506075"
        ruling(
            "2021-03-19",
            "If you declare exactly one creature as an attacker, each exalted ability on each permanent you control (including, perhaps, the attacking creature itself) will trigger."
        )
        ruling(
            "2021-03-19",
            "You must attack with exactly one creature for exalted abilities to trigger. Exalted abilities won't trigger if you attack a player with one creature and a planeswalker with another, for example, or if you attack with two creatures but one is removed from combat."
        )
        ruling(
            "2021-03-19",
            "Some effects put creatures onto the battlefield attacking. Since those creatures were never declared as attackers, they're ignored by exalted abilities. They won't cause exalted abilities to trigger. If any exalted abilities have already triggered (because exactly one creature was declared as an attacker), those abilities will resolve as normal even though there may now be multiple attackers."
        )
    }
}
