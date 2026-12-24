package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val VolrathSCurse = card("Volrath's Curse") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block, and its activated abilities can't be activated. That " +
        "creature's controller may sacrifice a permanent of their choice for that player to ignore this " +
        "effect until end of turn.\n" +
        "{1}{U}: Return this Aura to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = PreventActivatedAbilities(
            filter = GameObjectFilter.Permanent.attachedToBySource(),
            maySacrificeToIgnore = true
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bce63d86-8748-428a-aa9c-d3c0526537a2.jpg?1783946647"
        ruling("2016-06-08", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2004-10-04", "If the creature this card is on is sacrificed to this card, this card is put into the graveyard before the ability to unsummon it can be used.")
    }
}
