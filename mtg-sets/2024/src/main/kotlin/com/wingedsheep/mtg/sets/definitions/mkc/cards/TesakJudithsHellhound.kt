package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unleash
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TesakJudithsHellhound = card("Tesak, Judith's Hellhound") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Elemental Dog"
    power = 3
    toughness = 3
    oracleText = "Unleash (You may have this creature enter with a +1/+1 counter on it. It can't block as long as " +
        "it has a +1/+1 counter on it.)\n" +
        "Other Dogs you control have unleash.\n" +
        "Creatures you control with counters on them have haste.\n" +
        "Whenever Tesak attacks, add {R} for each attacking creature."

    unleash()

    staticAbility {
        ability = GrantKeyword(Keyword.UNLEASH, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dog"), excludeSelf = true))
    }

    staticAbility {
        ability = CantBlock(GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dog").withCounter(CounterType.PLUS_ONE_PLUS_ONE), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter()))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.AddMana(Color.RED, DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Anna Podedworna"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e563c13-7204-4cda-9b62-d46931fabcef.jpg?1783913042"
        ruling("2024-02-02", "You make the choice to have the creature with unleash enter the battlefield with a +1/+1 counter or not as it's entering the battlefield. At that point, it's too late for a player to respond to the creature spell by trying to counter it, for example.")
        ruling("2024-02-02", "Putting a +1/+1 counter on a creature with unleash that's already blocking won't remove it from combat. It will continue to block.")
        ruling("2024-02-02", "Count the number of attacking creatures when Tesak, Judith's Hellhound's last ability resolves, including Tesak itself if it's still on the battlefield, to determine how much mana to add.")
        ruling("2024-02-02", "A creature with unleash can't block if it has any +1/+1 counter on it, not just one put on it by the unleash ability.")
        ruling("2024-02-02", "The unleash ability applies no matter where the creature is entering the battlefield from.")
    }
}
