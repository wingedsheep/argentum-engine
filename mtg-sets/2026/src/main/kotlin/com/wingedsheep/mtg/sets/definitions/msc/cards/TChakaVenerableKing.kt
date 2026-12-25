package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val TChakaVenerableKing = card("T'Chaka, Venerable King") {
    manaCost = "{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Noble Hero"
    power = 2
    toughness = 2
    oracleText = "When T'Chaka enters, mill three cards, then you may put an artifact or land card from among the " +
        "milled cards into your hand.\n" +
        "{3}, Exile this card from your graveyard: You become the monarch. Activate only if you control " +
        "your commander."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val milled = gather(CardSource.TopOfLibrary(3, Player.You, isMill = true))
            toGraveyard(milled)
            val kept = chooseUpTo(
                1, from = milled, filter = GameObjectFilter.Artifact or GameObjectFilter.Land, showAllCards = true,
                prompt = "You may put an artifact or land card into your hand",
                selectedLabel = "Put into your hand", remainderLabel = "Leave in graveyard"
            )
            toHand(kept)
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.ExileSelf)
        effect = Effects.BecomeMonarch()
        activateFromZone = Zone.GRAVEYARD
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "L.A. Draws"
        flavorText = "\"I am king of Wakanda. A line unbroken. A crown unconquered.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28deeaf6-c32b-41f1-b94f-0ae303377ea0.jpg?1796744738"
    }
}
