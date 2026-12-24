package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GalactusDevourerOfWorlds = card("Galactus, Devourer of Worlds") {
    manaCost = "{10}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Elder Alien"
    power = 12
    toughness = 12
    oracleText = "Flying, trample, indestructible\n" +
        "When Galactus enters, exile target permanent.\n" +
        "Insatiable Hunger — Galactus attacks an opponent with the most life among your opponents each " +
        "combat if able unless you control a creature named Silver Surfer, Galactus's Herald."

    keywords(Keyword.FLYING, Keyword.TRAMPLE, Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Permanent)
        effect = Effects.Exile(t)
    }

    staticAbility {
        ability = MustAttack(defender = MustAttackDefender.OpponentWithMostLife)
        condition = Conditions.Not(Conditions.YouControl(GameObjectFilter.Creature.named("Silver Surfer, Galactus's Herald")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a9df9dd-a480-406c-ba28-94895fbfb574.jpg?1783903301"
    }
}
