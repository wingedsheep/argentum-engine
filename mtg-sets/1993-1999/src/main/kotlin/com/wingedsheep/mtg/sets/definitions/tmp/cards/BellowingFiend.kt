package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BellowingFiend = card("Bellowing Fiend") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature deals damage to a creature, this creature deals 3 damage to that " +
        "creature's controller and 3 damage to you."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyCreature)
        effect = Effects.DealDamage(3, EffectTarget.ControllerOfTriggeringEntity) then
            Effects.DealDamage(3, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26915b4b-ada1-45f3-b908-04a774011b66.jpg?1783946646"
    }
}
