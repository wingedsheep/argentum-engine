package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CourtOfBounty = card("Court of Bounty") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you become the monarch.\n" +
        "At the beginning of your upkeep, you may put a land card from your hand onto the battlefield. If " +
        "you're the monarch, instead you may put a creature or land card from your hand onto the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            condition = Conditions.YouAreTheMonarch,
            then = Effects.May(Patterns.Hand.putFromHand(filter = GameObjectFilter.CreatureOrLand)),
            otherwise = Effects.May(Patterns.Hand.putFromHand(filter = GameObjectFilter.Land)),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "220"
        artist = "Milivoj Ćeran"
        flavorText = "To grow is to triumph."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dcffbea4-0126-483d-87da-b20e3c0b88a7.jpg?1783928799"
        ruling("2020-11-10", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2020-11-10", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2020-11-10", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2020-11-10", "Court of Bounty's ability isn't the same as playing a land. You may still play a land for the turn if you put a land onto the battlefield with it.")
        ruling("2020-11-10", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2020-11-10", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
    }
}
