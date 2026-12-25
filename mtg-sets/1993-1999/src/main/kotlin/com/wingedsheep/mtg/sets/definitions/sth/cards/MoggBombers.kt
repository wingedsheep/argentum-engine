package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoggBombers = card("Mogg Bombers") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 3
    toughness = 4
    oracleText = "When another creature enters, sacrifice this creature and it deals 3 damage to target player or " +
        "planeswalker."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.SacrificeTarget(EffectTarget.Self) then Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Dermot Power"
        flavorText = "Behind every great mogg bomber is another mogg with a shovel and a basket."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16064ad4-eec2-4c32-b66d-a2bdb1a6191f.jpg?1783946555"
        ruling("2011-01-25", "If multiple creatures enter at the same time, the ability triggers once for each of them. You may choose a different target player or planeswalker for each time it triggers.")
        ruling("2011-01-25", "The damage is dealt whether or not you sacrifice the Mogg Bombers. For instance, if Mogg Bombers is destroyed or sacrificed in between the time when the ability triggers and when it resolves, then the targeted player will still be dealt 3 damage.")
        ruling("2004-10-04", "The Mogg Bombers do trigger on any creatures that enter at the same time they do.")
    }
}
