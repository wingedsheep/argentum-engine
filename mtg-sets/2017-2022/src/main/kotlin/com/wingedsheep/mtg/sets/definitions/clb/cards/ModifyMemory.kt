package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ModifyMemory = card("Modify Memory") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exchange control of two target creatures controlled by different players. If you control neither " +
        "creature, draw three cards."

    spell {
        val a = target(TargetFilter.Creature)
        val b = target(TargetFilter(GameObjectFilter.Creature.withControllerPredicate(ControllerPredicate.Not(ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.PlayerRef(Player.ControllerOf("first creature", a)))))))
        effect = Effects.ExchangeControl(a, b) then Effects.If(Conditions.And(Conditions.EntityMatches(a, GameObjectFilter.Creature.youDontControl()), Conditions.EntityMatches(b, GameObjectFilter.Creature.youDontControl())), Effects.DrawCards(3))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Dave Greco"
        flavorText = "Percival's clothes itched and his dinner was unpleasantly wriggly, but the kobold looked like he was having the time of his life."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f915b034-ab16-48a6-a151-71eaa0b542f9.jpg?1783922782"
    }
}
