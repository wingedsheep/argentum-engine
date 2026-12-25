package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

val CoinOfFate = card("Coin of Fate") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, surveil 1.\n" +
        "{3}{W}, {T}, Exile two creature cards from your graveyard, Sacrifice this artifact: An opponent " +
        "chooses one of the exiled cards. You put that card on the bottom of your library and return the " +
        "other to the battlefield tapped. You become the monarch."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Surveil(1)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{3}{W}"), Costs.Tap,
            Costs.ExileFromGraveyard(2, GameObjectFilter.Creature), Costs.SacrificeSelf
        )
        effect = Effects.Pipeline {
            val pair = gather(CardSource.ExiledAsCost)
            val bottom = chooseExactly(1, pair, chooser = Chooser.Opponent, prompt = "Choose a card to put on the bottom")
            toLibraryBottom(bottom)
            move(exclude(pair, bottom), CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
            run(Effects.BecomeMonarch())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Kotetsu Kinoshita"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cde3765f-e25c-4d16-b361-448167ed8736.jpg?1783906369"
        ruling("2025-06-06", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2025-06-06", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2025-06-06", "The game starts with no monarch. As a player becomes the monarch, the current monarch (if any) ceases being the monarch. There is never more than one monarch at a time.")
        ruling("2025-06-06", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2025-06-06", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
    }
}
