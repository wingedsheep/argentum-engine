package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

val AutonSoldier = card("Auton Soldier") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Alien Soldier"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any creature on the battlefield, except it isn't " +
        "legendary, is an artifact in addition to its other types, and has myriad. (Whenever it attacks, " +
        "for each opponent other than defending player, you may create a token copy that's tapped and " +
        "attacking that player or a planeswalker they control. Exile the tokens at end of combat.)"

    replacementEffect(
        EntersAsCopy(
            exceptions = CopyExceptions(
                removedSupertypes = setOf(Supertype.LEGENDARY),
                addedCardTypes = setOf(CardType.ARTIFACT),
                addedKeywords = setOf(Keyword.MYRIAD)
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Greg Opalinski"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cc35b82-a233-4460-968e-d90980fb2074.jpg?1783914672"
        ruling("2023-10-13", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2023-10-13", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won't trigger, including the myriad ability of the tokens. If there any costs to have a creature attack, those costs won't apply to the tokens.")
        ruling("2023-10-13", "The tokens all enter the battlefield at the same time.")
        ruling("2023-10-13", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it's attacking the player or a planeswalker they control.")
        ruling("2023-10-13", "The term \"defending player\" in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking at the time it became an attacking creature this combat, or the controller of the planeswalker or protector of the battle the creature was attacking at the time it became an attacking creature this combat.")
        ruling("2023-10-13", "If you choose not to have Auton Soldier enter the battlefield as a copy of another creature, it won't have myriad. It will also probably die due to having 0 toughness.")
        ruling("2023-10-13", "Each token created by the myriad ability will be a copy of whatever Auton Soldier is copying, along with the listed exceptions. However, it doesn't copy whether Auton Soldier is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2023-10-13", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the copied creature will also work.")
        ruling("2023-10-13", "You choose whether each token is attacking the player or a planeswalker they control as the token is created.")
    }
}
