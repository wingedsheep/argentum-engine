package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AminatouTheFateshifter = card("Aminatou, the Fateshifter") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Planeswalker — Aminatou"
    oracleText = "+1: Draw a card, then put a card from your hand on top of your library.\n" +
        "−1: Exile another target permanent you own, then return it to the battlefield under your control.\n" +
        "−6: Choose left or right. Each player gains control of all nonland permanents other than Aminatou " +
        "controlled by the next player in the chosen direction.\n" +
        "Aminatou, the Fateshifter can be your commander."

    startingLoyalty = 3

    loyaltyAbility(+1) {
        effect = Effects.DrawCards(1) then Effects.Pipeline {
            toLibraryTop(chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card to put on top of your library"))
        }
    }

    loyaltyAbility(-1) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.ownedByYou()).other())
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.Entity(t)), CardDestination.ToZone(Zone.EXILE))
            move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    // Taking from the left gives each permanent to its controller's right-hand neighbor.
    fun pass(direction: SeatDirection) = Effects.ForEachInGroup(
        GroupFilter(GameObjectFilter.NonlandPermanent, excludeSelf = true),
        Effects.GiveControl(
            EffectTarget.IterationEntity,
            EffectTarget.PlayerRef(Player.Neighbor(direction, from = Player.ControllerOfIterationEntity)),
        ),
    )

    loyaltyAbility(-6) {
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice("Left", pass(SeatDirection.RIGHT)),
                EffectChoice("Right", pass(SeatDirection.LEFT)),
            ),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "37"
        artist = "Seb McKinnon"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16b9f43a-9c3f-4bfa-9eb1-734189a4bb1f.jpg?1783934331"
        ruling("2018-07-13", "The effect of Aminatou's third ability lasts indefinitely. It continues to apply after Aminatou (or her controller) leaves the game.")
        ruling("2018-07-13", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2018-07-13", "In a multiplayer game, if a player leaves the game, all cards that player owns leave as well. The effect of Aminatou's third ability stops applying to all permanents that player controlled and control of them reverts to their previous controller.")
        ruling("2018-07-13", "In a two-player game, each player gains control of each permanent the other controls (aside from Aminatou) no matter which direction you choose.")
        ruling("2018-07-13", "As Aminatou's third ability resolves, you choose a direction, then each player takes control of their new permanents at the same time.")
        ruling("2018-07-13", "You draw a card and put one back all while Aminatou's first ability is resolving. Nothing can happen between the two, and no player may choose to take actions.")
        ruling("2018-07-13", "Once the exiled permanent returns, it's considered a new object with no relation to the object that it was. Auras attached to the exiled permanent will be put into their owners' graveyards. Equipment attached to the exiled permanent will become unattached and remain on the battlefield. Any counters on the exiled permanent will cease to exist.")
        ruling("2018-07-13", "Aminatou's second ability can target any permanent you own, including those another player controls.")
    }
}
