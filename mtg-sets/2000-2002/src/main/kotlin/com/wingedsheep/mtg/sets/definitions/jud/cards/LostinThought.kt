package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LostinThought = card("Lost in Thought") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block, and its activated abilities can't be activated. Its controller may exile three cards from their graveyard for that player to ignore this effect until end of turn."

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
            exileFromGraveyardToIgnore = 3,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5fb391a-2687-461d-b5ef-a494287ddb5d.jpg"
        ruling("2004-10-04", "The enchanted creature’s controller may exile the three cards whenever they have priority. This special action does not use the stack.")
        ruling("2016-06-08", "A colon separates the cost of an activated ability from its effect. For some keywords the colon appears in the reminder text.")
    }
}
