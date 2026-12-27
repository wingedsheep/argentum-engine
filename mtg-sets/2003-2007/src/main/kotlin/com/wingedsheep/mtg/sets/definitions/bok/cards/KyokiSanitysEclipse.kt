package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KyokiSanitysEclipse = card("Kyoki, Sanity's Eclipse") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Demon Spirit"
    power = 6
    toughness = 4
    oracleText = "Whenever you cast a Spirit or Arcane spell, target opponent exiles a card from their hand."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        val t = target(Targets.Opponent)
        effect = Patterns.Hand.exileFromHand(1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Paolo Parente"
        flavorText = "\"Kyoki, Eater of Minds, Corrupter of Thoughts, Bringer of Madness, Lord of Fear. Return, by our blood, and walk again.\"\n—Ogre chant"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc0969e6-f667-4e29-a038-8569022cce32.jpg?1783944198"
        ruling("2005-02-01", "Cards exiled by Kyoki’s ability are exiled face up.")
        ruling("2005-02-01", "Cards exiled by Kyoki’s ability stay exiled even if Kyoki leaves the battlefield.")
    }
}
