package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WeRideAtDawn = card("We Ride at Dawn") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Legendary creature spells you cast have convoke. (Your creatures can help cast those spells. Each " +
        "creature you tap while casting a legendary creature spell pays for {1} or one mana of that " +
        "creature's color.)\n" +
        "Whenever your commander attacks, create a 1/1 red Mercenary creature token with \"{T}: Target " +
        "creature you control gets +1/+0 until end of turn. Activate only as a sorcery.\""

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.CONVOKE, GameObjectFilter.Creature.legendary())
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.commander().ownedByYou()).attacks()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Mercenary"),
            colors = setOf(Color.RED),
            activatedAbilities = listOf(
                grantedActivatedAbility {
                    cost = Costs.Tap
                    val creature = target(TargetFilter.CreatureYouControl)
                    effect = Effects.ModifyStats(1, 0, creature)
                    timing = TimingRule.SorcerySpeed
                }
            ),
            imageUri = "https://cards.scryfall.io/normal/front/5/f/5f04607f-eed2-462e-897f-82e41e5f7049.jpg?1783911526"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Miguel Mercado"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd95daa3-c1f6-4f4c-8dde-ad5a50bfea00.jpg?1783911970"
        ruling("2024-04-12", "If you control another player’s commander, you won’t create a Mercenary when you attack with that creature. However, if another player controls your commander, you’ll create a Mercenary when it attacks.")
        ruling("2024-04-12", "If a creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell with convoke will result in the creature being tapped before you pay the spell’s costs. You won’t be able to tap it again for convoke. Similarly, if you sacrifice a creature to activate a mana ability while casting a spell with convoke, that creature won’t be on the battlefield when you pay the spell’s costs, so you won’t be able to tap it for convoke.")
        ruling("2024-04-12", "You can tap any untapped creature you control to convoke a spell, even one you haven’t controlled continuously since the beginning of your most recent turn.")
        ruling("2024-04-12", "If you have two commanders and they’re both declared as attackers, We Ride at Dawn’s last ability will trigger twice.")
        ruling("2024-04-12", "When calculating a spell’s total cost, include any alternative costs, additional costs, or anything else that increases or reduces the cost to cast the spell. Convoke applies after the total cost is calculated. Convoke doesn’t change a spell’s mana cost or mana value.")
    }
}
