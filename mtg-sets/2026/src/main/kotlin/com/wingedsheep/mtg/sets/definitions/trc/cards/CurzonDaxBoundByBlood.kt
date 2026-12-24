package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurzonDaxBoundByBlood = card("Curzon Dax, Bound by Blood") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Trill Warrior"
    power = 4
    toughness = 3
    oracleText = "Whenever another Klingon or Warrior you control dies, Curzon Dax deals 1 damage to each opponent.\n" +
        "When Curzon Dax dies, you may put a creature card with mana value 3 or less from your hand onto " +
        "the battlefield."

    triggeredAbility {
        trigger = Triggers.another((GameObjectFilter.Creature.youControl().withSubtype("Klingon") or GameObjectFilter.Creature.youControl().withSubtype("Warrior"))).dies()
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Creature.manaValueAtMost(3))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Wonchun Choi"
        flavorText = "A blood oath means this life *and* the next."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb369f4f-e20a-479d-8e35-8466b05375f7.jpg?1793197414"
        ruling("2026-10-07", "If a card in your hand has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}
