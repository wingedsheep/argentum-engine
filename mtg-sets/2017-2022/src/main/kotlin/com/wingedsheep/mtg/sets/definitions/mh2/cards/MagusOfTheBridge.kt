package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagusOfTheBridge = card("Magus of the Bridge") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 4
    toughness = 4
    oracleText = "Whenever a nontoken creature is put into your graveyard from the battlefield, create a 2/2 black Zombie creature token.\n" +
        "When a creature is put into an opponent's graveyard from the battlefield, exile this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().ownedByYou()).dies()
        effect = Effects.CreateToken(
            2, 2, setOf(Color.BLACK), setOf("Zombie"),
            imageUri = "https://cards.scryfall.io/normal/front/3/0/3031bec1-c6dc-441f-9391-458bb1577c56.jpg?1783926591"
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByOpponent()).dies()
        effect = Effects.Exile(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Bryan Sola"
        flavorText = "\"The dead know their place.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ec4b7d1-16ed-4cc3-8db3-12fb8f25658c.jpg?1783926859"
        ruling("2021-06-18", "Neither ability cares who controlled the creature that died, only which graveyard it was put into. This means that if an opponent controls a creature you own, its death causes Magus of the Bridge's first ability to trigger, not its second.")
        ruling("2021-06-18", "Unlike its namesake, Bridge from Below, the Magus's abilities work only while it's on the battlefield. They do not work while it is in your graveyard.")
        ruling("2021-06-18", "A token's owner is the player who created it, which may be different from the player who controls it or, in some weird cases, different than the player under whose control it entered the battlefield.")
    }
}
