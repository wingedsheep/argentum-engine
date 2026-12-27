package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SoulStrikeTechnique = card("Soul-Strike Technique") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+1 and has vigilance.\n" +
        "When enchanted creature dies, manifest the top card of your library. (Put it onto the battlefield face down as a 2/2 creature. Turn it face up any time for its mana cost if it's a creature card.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Patterns.Library.manifest()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Joe Slucher"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6ab5f70-8f69-467f-9fa5-f69181edcb80.jpg?1783933153"
        ruling("2019-06-14", "Any time you have priority, you may turn a manifested creature face up by revealing that it’s a creature card (ignoring any type-changing effects that might be applying to it) and paying its mana cost. This is a special action. It doesn’t use the stack and can’t be responded to.")
        ruling("2019-06-14", "If a face-down permanent you control leaves the battlefield, you must reveal it. You must also reveal all face-down spells and permanents you control if you leave the game or if the game ends.")
        ruling("2019-06-14", "Because face-down creatures don’t have a name, they can’t have the same name as any other creature or share any creature types with any other creature, even another face-down creature.")
        ruling("2019-06-14", "The face-down characteristics of a permanent are copiable values. If another object becomes a copy of a face-down creature or if a token is created that’s a copy of a face-down creature, that new object is a 2/2 colorless face-up creature with no abilities.")
        ruling("2019-06-14", "A permanent that turns face up changes characteristics but is otherwise the same permanent. Turning a permanent face up doesn’t change whether that permanent is tapped or untapped. Spells and abilities that were targeting that permanent still target it, and Auras and Equipment that were attached to the permanent are still attached to it. If anything now targets or is attached to the creature illegally, the game rules will clean this up as appropriate.")
        ruling("2019-06-14", "The face-down permanent is a 2/2 creature with no name, mana cost, creature types, or abilities. It’s colorless and has a mana value of 0. Other effects that apply to the permanent can still grant or change any of these characteristics.")
        ruling("2019-06-14", "If an effect tries to return a face-down creature to the battlefield after it leaves (such as Astral Drift’s delayed triggered ability), that effect returns the card face up. If it tries to put an instant or sorcery card onto the battlefield this way, that card remains in its current zone instead.")
        ruling("2019-06-14", "Because the permanent is on the battlefield both before and after it’s turned face up, turning a permanent face up doesn’t cause any enters-the-battlefield abilities to trigger.")
        ruling("2019-06-14", "At any time, you can look at a face-down permanent you control. You can’t look at face-down permanents you don’t control unless an effect instructs you to do so.")
    }
}
