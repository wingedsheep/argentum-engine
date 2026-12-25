package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Shelter = card("Shelter") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature you control gains protection from the color of your choice until end of turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(t)) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Christopher Moeller"
        flavorText = "Good strategists seize opportunities. Great strategists make their own."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c726ab3-1692-4e14-ab21-664a1679bc53.jpg?1783945271"
        ruling("2019-06-14", "You can’t choose “artifact” or “colorless” as Shelter asks you to choose a color, since those are not colors.")
        ruling("2019-06-14", "Protection from a color means that the target creature can’t be blocked by creatures of that color, can’t be the target of spells of that color or abilities from sources of that color, can’t be enchanted or equipped by Auras or Equipment of that color, and all damage that sources of that color would deal to it is prevented. Nothing other than these events is prevented or illegal.")
        ruling("2019-06-14", "A permanent gaining protection may cause a spell or ability on the stack to have an illegal target. As a spell or ability tries to resolve, if all its targets are illegal, that spell or ability doesn’t resolve. None of its effects happen, including effects unrelated to the target. If at least one target is still legal, the spell or ability does as much as it can to the remaining legal targets, and its other effects still happen.")
        ruling("2019-06-14", "The legality of a spell’s targets is checked only as that spell begins to resolve. If Shelter gives the targeted creature protection from white, you’ll still draw a card.")
    }
}
