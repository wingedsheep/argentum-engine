package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mirror Sheen
 * {1}{U/R}{U/R}
 * Enchantment
 * {1}{U/R}{U/R}: Copy target instant or sorcery spell that targets you. You may choose new targets
 * for the copy.
 *
 * "That targets you" is [CardPredicate.TargetsPlayer] beside the instant-or-sorcery test, as on
 * Psychic Rebuttal: the spell may have other targets too, and it doesn't matter who controls it
 * (rulings). The copy is Twincast's [Effects.CopyTargetSpell], controlled by Mirror Sheen's
 * controller, with the retarget choice on.
 */
val MirrorSheen = card("Mirror Sheen") {
    manaCost = "{1}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Enchantment"
    oracleText = "{1}{U/R}{U/R}: Copy target instant or sorcery spell that targets you. " +
        "You may choose new targets for the copy."

    activatedAbility {
        cost = Costs.Mana("{1}{U/R}{U/R}")
        val spell = target(
            TargetFilter(
                GameObjectFilter(
                    cardPredicates = listOf(
                        CardPredicate.Or(listOf(CardPredicate.IsInstant, CardPredicate.IsSorcery)),
                        CardPredicate.TargetsPlayer(Player.You),
                    )
                ),
                zone = Zone.STACK,
            )
        )
        effect = Effects.CopyTargetSpell(spell)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "John Avon"
        flavorText = "Even treefolk witches steer clear of the unpredictable woods near Glen Elendra. " +
            "Spells refract off the glamer-polished trees and the eyes of lurking pucas."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e26b31ce-416f-4309-b591-798cf12175af.jpg?1783942671"
        ruling("2008-08-01", "The targeted spell can have any number of targets, as long as you are one of them.")
        ruling("2008-08-01", "It doesn't matter who controls the spell.")
        ruling("2008-08-01", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them.")
    }
}
