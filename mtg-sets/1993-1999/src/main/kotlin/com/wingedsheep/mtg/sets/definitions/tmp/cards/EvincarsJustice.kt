package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EvincarsJustice = card("Evincar's Justice") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Evincar's Justice deals 2 damage to each creature and each player."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.DealDamage(2, EffectTarget.IterationEntity)) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(2, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "134"
        artist = "Hannibal King"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d53f46f-b069-4b34-af4b-98143328c078.jpg?1783946639"
    }
}
