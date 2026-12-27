package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LakeSilencio = card("Lake Silencio") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "Still Point in Time — All spells have split second. (As long as a spell with split second is on the stack, players can't cast spells or activate abilities that aren't mana abilities.)\nWhenever chaos ensues, Lake Silencio deals 6 damage to target creature an opponent controls. If a creature dealt damage this way would die this turn, exile it instead."

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.SPLIT_SECOND, GameObjectFilter.Any, player = Player.Each)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val creature = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.DealDamage(6, creature, storeDamagedAs = "damaged") then
            Effects.ForEachInCollection(CollectionSlot("damaged"), Effects.MarkExileOnDeath(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "587"
        artist = "John Di Giovanni"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45091d2b-d872-4beb-af87-7675aaf0c2c8.jpg?1783914467"
        ruling("2023-10-13", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
        ruling("2023-10-13", "Players may turn face-down creatures face up while a spell with split second is on the stack.")
        ruling("2023-10-13", "If a triggered ability causes the planar controller to planeswalk away from Lake Silencio, its ability no longer gives spells split second and players can respond to spells and abilities as normal.")
        ruling("2023-10-13", "If the resolution of a triggered ability involves casting a spell, that spell can't be cast if a spell with split second is on the stack.")
        ruling("2023-10-13", "Casting a spell with split second won't affect spells and abilities that are already on the stack.")
        ruling("2023-10-13", "Players still get priority while a spell with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2023-10-13", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
    }
}
