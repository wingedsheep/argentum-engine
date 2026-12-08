package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Nyxathid
 * {1}{B}{B}
 * Creature — Elemental
 * 7/7
 * As this creature enters, choose an opponent.
 * This creature gets -1/-1 for each card in the chosen player's hand.
 *
 * The entry choice is The Rack's [EntersWithChoice]`(ChoiceType.OPPONENT)`, stored under
 * `ChoiceSlot.OPPONENT`; the shrink is Grim Strider's self-scoped [GrantDynamicStats] counting
 * [Player.ChosenOpponent]'s hand instead of yours. The two abilities are linked through the stored
 * choice: with no choice recorded (a copy of Nyxathid) or once the chosen player has left the game
 * the count reads zero, matching the rulings.
 */
val Nyxathid = card("Nyxathid") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental"
    power = 7
    toughness = 7
    oracleText = "As this creature enters, choose an opponent.\n" +
        "This creature gets -1/-1 for each card in the chosen player's hand."

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    staticAbility {
        val negChosenHand = -DynamicAmounts.zone(Player.ChosenOpponent, Zone.HAND).count()
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = negChosenHand,
            toughnessBonus = negChosenHand
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Raymond Swanland"
        flavorText = "Born of volcanic forces, it thrives on the absolute panic it inspires."
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80c706ef-5a31-419d-83a3-d60522c14451.jpg?1783942482"
        ruling(
            "2009-02-01",
            "Nyxathid tracks the hand size of the chosen player even if that player ceases to be an " +
                "opponent of its controller. (This could happen if that player gains control of Nyxathid, for example.)"
        )
        ruling(
            "2009-02-01",
            "In a multiplayer game, if the chosen player leaves the game, Nyxathid's second ability simply " +
                "won't do anything anymore."
        )
        ruling(
            "2009-02-01",
            "Nyxathid's two abilities are linked: The second one refers only to the player chosen by the first " +
                "one. If another creature becomes a copy of Nyxathid (due to Mirrorweave, for example), the second " +
                "ability won't do anything because a player was never chosen as a result of the first ability. This " +
                "is true even if a different ability allowed a player to be chosen as that creature entered."
        )
    }
}
