package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KelsFightFixer = card("Kels, Fight Fixer") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "BU"
    typeLine = "Legendary Creature — Azra Warlock"
    power = 4
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever you sacrifice a creature, you may pay {U/B}. If you do, draw a card. ({U/B} can be paid with either {U} or {B}.)\n" +
        "{1}, Sacrifice a creature: Kels gains indestructible until end of turn."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Creature)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{U/B}"),
            then = Effects.DrawCards(1)
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b70d445b-d3d6-4f7c-b9ea-bed6a26d4a2a.jpg?1783930505"
        ruling("2020-06-23", "A legendary permanent that is put into a graveyard because of the \"legend rule\" isn't sacrificed.")
        ruling("2020-06-23", "You can activate Kels's last ability even if nothing's about to destroy it and even if it already has indestructible.")
        ruling("2020-06-23", "If you sacrifice Kels, its middle ability triggers. It also triggers for any other creatures you sacrifice at the same time. You can sacrifice Kels to pay the cost of its own ability.")
        ruling("2020-06-23", "Kels's middle ability is a triggered ability, not an activated ability. It doesn't allow you to sacrifice a permanent whenever you want; rather, you need some other way of sacrificing permanents, such as Kels's last ability.")
        ruling("2020-06-23", "While resolving Kels's middle ability, you can't pay {U/B} more than once to draw more than one card.")
        ruling("2020-06-23", "If you sacrifice a permanent as part of a spell or activated ability's cost, Kels's middle ability will resolve before that spell or ability.")
    }
}
