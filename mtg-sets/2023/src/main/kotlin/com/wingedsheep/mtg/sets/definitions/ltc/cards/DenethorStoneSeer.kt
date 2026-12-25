package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DenethorStoneSeer = card("Denethor, Stone Seer") {
    manaCost = "{1}{U}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Noble"
    power = 1
    toughness = 3
    oracleText = "When Denethor enters, scry 2.\n" +
        "{3}{R}, {T}, Sacrifice Denethor: Target player becomes the monarch. Denethor deals 3 damage to " +
        "any target."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Scry(2)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{R}"), Costs.Tap, Costs.SacrificeSelf)
        val player = target(Targets.Player)
        val recipient = target(Targets.Any)
        effect = Effects.BecomeMonarch(player) then Effects.DealDamage(3, recipient)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Bruno Biazotto"
        flavorText = "\"You may triumph on the field, for a day. But against the Power that now arises there is no victory.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d32d3d8a-7450-4a29-abc7-f472426f0c28.jpg?1783916033"
        ruling("2023-06-16", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2023-06-16", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-06-16", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2023-06-16", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2023-06-16", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
    }
}
