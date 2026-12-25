package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LiberatedLivestock = card("Liberated Livestock") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Bird Ox"
    power = 4
    toughness = 6
    oracleText = "When this creature dies, create a 1/1 white Cat creature token with lifelink, a 1/1 white Bird " +
        "creature token with flying, and a 2/4 white Ox creature token. For each of those tokens, you may " +
        "put an Aura card from your hand and/or graveyard onto the battlefield attached to it."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateTokensTogether(
            Effects.CreateToken(
                power = 1, toughness = 1, colors = setOf(Color.WHITE),
                creatureTypes = setOf("Cat"), keywords = setOf(Keyword.LIFELINK),
                imageUri = "https://cards.scryfall.io/normal/front/9/0/902fba98-92b7-461b-ac6e-29cb2c4e307f.jpg?1783907681"
            ),
            Effects.CreateToken(
                power = 1, toughness = 1, colors = setOf(Color.WHITE),
                creatureTypes = setOf("Bird"), keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/4/b/4b0c59f8-b407-47e7-8885-8c968f4ceecf.jpg?1783914993"
            ),
            Effects.CreateToken(
                power = 2, toughness = 4, colors = setOf(Color.WHITE),
                creatureTypes = setOf("Ox"),
                imageUri = "https://cards.scryfall.io/normal/front/1/5/15e94825-98a8-40f1-8f61-83c79885fec0.jpg?1783915233"
            )
        ) then Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.Pipeline {
            val auras = gather(CardSource.FromMultipleZones(
                zones = listOf(Zone.HAND, Zone.GRAVEYARD),
                filter = GameObjectFilter.Enchantment.withSubtype("Aura").couldAttachTo(EffectTarget.IterationEntity)
            ))
            val chosen = chooseUpTo(1, auras, prompt = "Choose an Aura for this token")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), attachTo = EffectTarget.IterationEntity)
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Kisung Koh"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f22f4c5a-fe42-4511-be96-78e0e807e704.jpg?1783914989"
        ruling("2023-09-01", "If Liberated Livestock's ability causes more than the expected number of tokens to be created (due to an effect such as that of Doubling Season), you may put an Aura card from your hand and/or graveyard onto the battlefield attached to each of the additional tokens as well.")
        ruling("2023-09-01", "If you attempt to put an Aura onto the battlefield this way and that Aura can't legally be attached to the token, that Aura does not enter the battlefield at all. Instead, it will stay in its previous zone.")
    }
}
