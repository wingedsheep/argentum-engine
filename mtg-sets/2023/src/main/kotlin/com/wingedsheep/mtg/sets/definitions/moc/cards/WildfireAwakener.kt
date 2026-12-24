package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity

val WildfireAwakener = card("Wildfire Awakener") {
    manaCost = "{X}{1}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 2
    oracleText = "Convoke (Your creatures can help cast this spell. Each creature you tap while casting this spell " +
        "pays for {1} or one mana of that creature's color.)\n" +
        "When this creature enters, create X 1/1 red Elemental creature tokens with \"Whenever this token " +
        "becomes tapped, it deals 1 damage to target player.\""

    keywords(Keyword.CONVOKE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.castX(),
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.RED),
            triggeredAbilities = listOf(grantedTriggeredAbility {
                trigger = Triggers.self.becomesTapped()
                val player = target(Targets.Player)
                effect = Effects.DealDamage(1, player)
            }),
            imageUri = "https://cards.scryfall.io/normal/front/e/4/e4c5edb6-58be-4e61-9c3a-699816f9160f.jpg?1783916647"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/824331ff-3055-4628-8486-7d0dd088eec8.jpg?1783917271"
        ruling("2024-01-12", "You can tap any untapped creature you control to convoke a spell, even one you haven't controlled continuously since the beginning of your most recent turn.")
        ruling("2024-01-12", "When calculating a spell's total cost, include any alternative costs, additional costs, or anything else that increases or reduces the cost to cast the spell. Convoke applies after the total cost is calculated. Convoke doesn't change a spell's mana cost or mana value.")
        ruling("2024-01-12", "Tapping an untapped creature that's attacking or blocking to convoke a spell won't cause that creature to stop attacking or blocking.")
        ruling("2024-01-12", "Because convoke isn't an alternative cost, it can be used in conjunction with alternative costs.")
        ruling("2024-01-12", "Tapping a multicolored creature using convoke will pay for {1} or one mana of your choice of any of that creature's colors.")
        ruling("2024-01-12", "If a creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell with convoke will result in the creature being tapped before you pay the spell's costs. You won't be able to tap it again for convoke. Similarly, if you sacrifice a creature to activate a mana ability while casting a spell with convoke, that creature won't be on the battlefield when you pay the spell's costs, so you won't be able to tap it for convoke.")
    }
}
