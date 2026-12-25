package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LazotepSliver = card("Lazotep Sliver") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Sliver"
    power = 4
    toughness = 4
    oracleText = "Sliver creatures you control have afflict 2. (Whenever a creature with afflict 2 becomes blocked, " +
        "defending player loses 2 life.)\n" +
        "Whenever a nontoken Sliver you control dies, amass Slivers 2. (Put two +1/+1 counters on an Army " +
        "you control. It's also a Sliver. If you don't control an Army, create a 0/0 black Sliver Army " +
        "creature token first.)"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.becomesBlocked()
                effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.DefendingPlayer))
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").youControl())
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Sliver").youControl().nontoken()).dies()
        effect = Effects.Amass(2, "Sliver")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "733"
        artist = "Maxime Minard"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/517f7b4d-2997-412b-8e25-315d93d1603a.jpg?1783915481"
        ruling("2023-07-28", "To amass Slivers 2, if you don't control an Army creature, create a 0/0 black Sliver Army creature token. Then you choose an Army creature you control and put 2 +1/+1 counters on it. If that Army isn't already a Sliver, it becomes a Sliver in addition to its other types.")
        ruling("2023-07-28", "If you don't control an Army, the Sliver Army token you create enters the battlefield as a 0/0 creature before receiving counters. Any abilities that trigger when a creature with a certain power enters the battlefield, such as that of Mentor of the Meek, will see the token enter as a 0/0 creature before it gets +1/+1 counters.")
        ruling("2023-07-28", "If multiple creatures block a creature with afflict, afflict triggers only once.")
        ruling("2023-07-28", "Afflict causes the defending player to lose life; it's not damage or combat damage.")
        ruling("2023-07-28", "Afflict resolves before combat damage is dealt. If this loss of life brings a player to 0 life or less, that player loses the game immediately. A blocking creature with lifelink won't deal combat damage in time to save that player.")
        ruling("2023-07-28", "If a creature is attacking a planeswalker, that planeswalker's controller is the defending player. If a creature is attacking a battle, that battle's protector is the defending player.")
        ruling("2023-07-28", "If a creature has multiple instances of afflict, each triggers separately.")
        ruling("2023-07-28", "In the rare case that you control multiple Army creatures (perhaps because you played a creature with changeling) while you amass Slivers, you choose which of your Army creatures to put the +1/+1 counters on. If that creature isn't a Sliver, it becomes a Sliver in addition to its other types.")
    }
}
