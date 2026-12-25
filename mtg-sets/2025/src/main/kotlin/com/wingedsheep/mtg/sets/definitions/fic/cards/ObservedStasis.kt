package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ObservedStasis = card("Observed Stasis") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Enchant creature an opponent controls\n" +
        "When this Aura enters, remove enchanted creature from combat. Then draw a card for each tapped " +
        "creature its controller controls.\n" +
        "Enchanted creature loses all abilities and can't attack or block."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.CreatureOpponentControls)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.RemoveFromCombat(EffectTarget.EnchantedCreature) then
            Effects.DrawCards(DynamicAmounts.battlefield(
                Player.ControllerOf("enchanted creature", EffectTarget.EnchantedCreature),
                GameObjectFilter.Creature.tapped()
            ).count())
    }

    staticAbility {
        ability = LoseAllAbilities()
    }

    staticAbility {
        ability = CantAttack(GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Toni Infante"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6301c10c-8c27-4595-a0a7-30c621332b2c.jpg?1783906361"
        ruling("2025-06-06", "Removing the enchanted creature from combat doesn't cause it to untap.")
    }
}
