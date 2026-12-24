package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val CourtOfLocthwain = card("Court of Locthwain") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you become the monarch.\n" +
        "At the beginning of your upkeep, exile the top card of target opponent's library. You may play " +
        "that card for as long as it remains exiled, and mana of any type can be spent to cast it. If " +
        "you're the monarch, until end of turn, you may cast a spell from among cards exiled with this " +
        "enchantment without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.TargetOpponent))
            exile(top, owner = Player.TargetOpponent, linkToSource = true)
            run(Effects.GrantMayPlayFromExile(top, MayPlayExpiry.Permanent, withAnyManaType = true))

            ifThen(Conditions.YouAreTheMonarch) {
                val linked = gather(CardSource.FromLinkedExile())
                run(Effects.GrantMayPlayFromExile(
                    linked, nonLandOnly = true, maxPlays = 1, withoutPayingManaCost = true
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Julie Dillon"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8e1f698-1c04-4f31-aeaa-b796c5eb5070.jpg?1783914984"
        ruling("2023-09-01", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2023-09-01", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-09-01", "The game starts with no monarch. As a player becomes the monarch, the current monarch (if any) ceases being the monarch. There is never more than one monarch at a time.")
        ruling("2023-09-01", "You pay the costs for an exiled card if you cast it. You may pay any alternative costs the card has rather than the card's mana cost.")
        ruling("2023-09-01", "You may play the exiled cards (and spend mana of any type to do so) even if Court of Locthwain leaves the battlefield. If another player gains control of Court of Locthwain, that player can't play the cards, and you still can.")
        ruling("2023-09-01", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2023-09-01", "The six types of mana are white, blue, black, red, green, and colorless. Snow mana is not a type of mana. Court of Locthwain won't let you pay a snow cost using mana produced by a nonsnow source.")
        ruling("2023-09-01", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
    }
}
