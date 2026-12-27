package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RadiantEpicure = card("Radiant Epicure") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Wizard"
    power = 5
    toughness = 5
    oracleText = "Converge — When this creature enters, each opponent loses X life and you gain X life, where X is the number of colors of mana spent to cast this spell."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.LoseLife(DynamicAmounts.colorsOfManaSpent(), EffectTarget.PlayerRef(Player.EachOpponent)) then
            Effects.GainLife(DynamicAmounts.colorsOfManaSpent())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Christina Davis"
        flavorText = "Taste is not a sensation for the tongue alone."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48c99e55-c605-4519-a52a-39dfdbabb44a.jpg?1783926856"
        ruling("2021-06-18", "If you cast a spell with converge without spending any mana to cast it (perhaps because an effect allowed you to cast it without paying its mana cost), then the number of colors spent to cast it will be zero.")
        ruling("2021-06-18", "If there are any alternative or additional costs to cast a spell with a converge ability, the colors of mana spent to pay those costs will count.")
        ruling("2021-06-18", "Unless a spell or ability allows you to, you can't choose to pay more mana for a spell with a converge ability just to spend more colors of mana. Likewise, if a spell or ability reduces the amount of mana it costs you to cast a spell with converge, you can't ignore that cost reduction in order to spend more colors of mana.")
        ruling("2021-06-18", "If a spell with a converge ability is copied, no mana was spent to cast the copy, so the number of colors of mana spent to cast the spell will be zero. The number of colors spent to cast the original spell is not copied.")
        ruling("2021-06-18", "The maximum number of colors of mana you can spend to cast a spell is five. Colorless is not a color. Note that the cost of a spell with converge may limit how many colors of mana you can spend.")
    }
}
