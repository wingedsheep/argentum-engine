package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CopiedAbilities
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ManascapeRefractor = card("Manascape Refractor") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "This artifact has all activated abilities of all lands on the battlefield.\n" +
        "You may spend mana as though it were mana of any color to pay the activation costs of this " +
        "artifact's abilities."

    replacementEffect(EntersTapped())

    staticAbility {
        ability = GainActivatedAbilitiesOfPermanents(
            grantedTo = GroupFilter.source(),
            sourceFilter = GameObjectFilter.Land,
            abilities = CopiedAbilities.ALL,
            spendAsThoughAnyColor = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f164226-99e4-474e-a67d-b3fbff015a64.jpg?1783931207"
        ruling("2020-04-17", "If Manascape Refractor gains an activated ability that's normally linked to another activated ability of the card it came from, those two abilities Manascape Refractor gains are linked for as long as that card remains on the battlefield.")
        ruling("2020-04-17", "Lands with a basic land type have an intrinsic activated mana ability corresponding to their basic land type. Manascape Refractor has those abilities, too.")
        ruling("2020-04-17", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities are activated abilities and will have colons in their reminder text. Manascape Refractor won't gain triggered abilities (which start with \"when,\" \"whenever,\" or \"at\").")
        ruling("2020-04-17", "If Manascape Refractor gains an activated ability that's normally linked to a non-activated ability of the card it came from, the ability Manascape Refractor has isn't linked to any ability.")
    }
}
