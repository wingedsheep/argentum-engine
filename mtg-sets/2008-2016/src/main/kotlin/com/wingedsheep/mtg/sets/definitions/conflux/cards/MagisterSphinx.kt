package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Magister Sphinx
 * {4}{W}{U}{B}
 * Artifact Creature — Sphinx
 * 5/5
 * Flying
 * When this creature enters, target player's life total becomes 10.
 *
 * The ETB is [Effects.SetLifeTotal] aimed at a targeted player, the same shape as Beacon of
 * Immortality; the executor turns the change into life gain or life loss as the rules require.
 */
val MagisterSphinx = card("Magister Sphinx") {
    manaCost = "{4}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Artifact Creature — Sphinx"
    power = 5
    toughness = 5
    oracleText = "Flying\nWhen this creature enters, target player's life total becomes 10."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.SetLifeTotal(10, player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Steven Belledin"
        flavorText = "\"These benighted worlds are thick with ignorance. I will educate them. They will listen, or they will die.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd2abff9-6927-42cc-8cf1-a0876d3a45d7.jpg"
    }
}
