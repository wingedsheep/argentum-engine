package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThijarianWitness = card("Thijarian Witness") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Alien Cleric"
    power = 0
    toughness = 4
    oracleText = "Flash\n" +
        "Bear Witness — Whenever another creature dies, if it was attacking or blocking alone, exile it " +
        "and investigate. (Create a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a " +
        "card.\")"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.notSourceItself().withStatePredicate(StatePredicate.AttackingOrBlockingAlone)).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD) then Effects.Investigate()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "John Tedrick"
        flavorText = "\"We honor the lost as we cannot honor our own.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da05e23b-419f-4023-9ad4-1227bb1b53be.jpg?1783914641"
    }
}
