package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GaghSlinger = card("Gagh Slinger") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Klingon Warrior"
    power = 3
    toughness = 2
    oracleText = "Klingon spells and Warrior spells you cast cost {1} less to cast.\n" +
        "Whenever another Klingon or Warrior you control enters, this creature deals 1 damage to each " +
        "opponent."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withAnySubtype("Klingon", "Warrior")),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    triggeredAbility {
        trigger = Triggers.another((GameObjectFilter.Creature.youControl().withSubtype("Klingon") or GameObjectFilter.Creature.youControl().withSubtype("Warrior"))).enters()
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Pavel Kolomeyets"
        flavorText = "\"Ha! Do not worry, human! I would never cook *gagh* long enough to kill it. Ruins the mouthfeel.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fadaa56c-5d59-4c4c-bece-9c407cedd05b.jpg?1793197011"
        ruling("2026-10-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2026-10-07", "Spells you cast that have both types cost {1} less to cast, not {2} less.")
    }
}
