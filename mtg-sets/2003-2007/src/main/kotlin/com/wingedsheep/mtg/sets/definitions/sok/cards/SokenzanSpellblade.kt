package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SokenzanSpellblade = card("Sokenzan Spellblade") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Samurai Shaman"
    power = 2
    toughness = 3
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "{1}{R}: This creature gets +X/+0 until end of turn, where X is the number of cards in your hand."

    keywordAbility(KeywordAbility.bushido(1))

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.ModifyStats(DynamicAmounts.cardsInYourHand(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/500eeccb-aee2-48d4-8a43-bb9668f1c1ab.jpg?1783944144"
    }
}
