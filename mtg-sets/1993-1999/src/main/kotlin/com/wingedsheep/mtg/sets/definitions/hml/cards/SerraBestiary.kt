package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SerraBestiary = card("Serra Bestiary") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, sacrifice this Aura unless you pay {W}{W}.\n" +
        "Enchanted creature can't attack or block, and its activated abilities with {T} in their costs " +
        "can't be activated."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana(ManaCost.parse("{W}{W}")),
            suffer = SacrificeSelfEffect
        )
    }

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }
    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }
    staticAbility {
        ability = PreventActivatedAbilities(
            filter = GameObjectFilter.Permanent.attachedToBySource(),
            tapSymbolOnly = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Anson Maddocks"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aab1c8b8-9b3e-444a-a12c-bd09ec899641.jpg?1783947300"
        ruling("2016-06-08", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2004-10-04", "Does prevent the use of activated mana abilities with {T} in the cost.")
    }
}
