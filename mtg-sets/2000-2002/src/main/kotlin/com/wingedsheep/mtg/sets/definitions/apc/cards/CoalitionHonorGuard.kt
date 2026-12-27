package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.OpponentsMustTargetSubtype

val CoalitionHonorGuard = card("Coalition Honor Guard") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Flagbearer"
    power = 2
    toughness = 4
    oracleText = "While an opponent is choosing targets as part of casting a spell they control or activating an " +
        "ability they control, that player must choose at least one Flagbearer on the battlefield if able."

    staticAbility {
        ability = OpponentsMustTargetSubtype("Flagbearer")
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Eric Peterson"
        flavorText = "Giving little thought to their own defense, they carried the flag that united their army."
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5b7be3e-b4af-46d4-bcc6-b44c651f2012.jpg?1783945358"
        ruling("2016-06-08", "Any player’s Flagbearer may be targeted. For example, if each player controls a Coalition Honor Guard, Seal of Strength’s ability may target any of them.")
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text. Triggered abilities (written with “when,” “whenever,” or “at”) don’t have to target a Flagbearer.")
        ruling("2016-06-08", "If a spell or ability’s targets are changed, or if a copy of a spell or ability is put onto the stack and has new targets chosen, it doesn’t have to target a Flagbearer.")
    }
}
