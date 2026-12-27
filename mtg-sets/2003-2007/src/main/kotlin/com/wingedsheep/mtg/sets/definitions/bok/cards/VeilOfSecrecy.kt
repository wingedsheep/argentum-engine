package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VeilOfSecrecy = card("Veil of Secrecy") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Arcane"
    oracleText = "Target creature gains shroud until end of turn and can't be blocked this turn. (A creature with shroud can't be the target of spells or abilities.)\n" +
        "Splice onto Arcane—Return a blue creature you control to its owner's hand. (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice(Costs.additional.ReturnToHand(GameObjectFilter.Creature.withColor(Color.BLUE)))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.SHROUD, t) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/329ae5c2-4f97-4315-b03f-c061eed3ed79.jpg?1783944202"
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
    }
}
