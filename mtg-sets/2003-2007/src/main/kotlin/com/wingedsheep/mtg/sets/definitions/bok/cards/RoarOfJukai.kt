package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RoarOfJukai = card("Roar of Jukai") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Arcane"
    oracleText = "If you control a Forest, each blocked creature gets +2/+2 until end of turn.\n" +
        "Splice onto Arcane—An opponent gains 5 life. (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice(Costs.additional.OthersGainLife(5))

    spell {
        effect = Effects.If(
            Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.FOREST)),
            Patterns.Group.modifyStatsForAll(2, 2, GroupFilter(GameObjectFilter.Creature.blocked()))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66b70649-12f8-47b9-9959-40323684a777.jpg?1783944182"
        ruling("2005-02-01", "Roar of Jukai can be cast even if you don’t control a Forest or there are no blocked creatures. If you control no Forests or if there are no blocked creatures, the spell does nothing.")
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
    }
}
