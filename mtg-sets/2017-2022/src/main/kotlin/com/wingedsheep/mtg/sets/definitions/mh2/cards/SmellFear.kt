package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SmellFear = card("Smell Fear") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Proliferate. (Choose any number of permanents and/or players, then give each another counter of each kind already there.)\n" +
        "Target creature you control fights up to one target creature you don't control."

    spell {
        val ours = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.Creature.youDontControl(), optional = true)
        effect = Effects.Proliferate() then Effects.Fight(ours, theirs)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "173"
        artist = "Cristi Balanescu"
        flavorText = "\"It's fun when they run a little.\"\n—Wasitora, Nekoru queen"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/956a2a42-6a91-45b5-99f1-87c2cf1dd608.jpg?1783926826"
        ruling("2021-06-18", "You cannot cast Smell Fear without any targets just to proliferate. You must choose at least one creature you control as a target to cast this spell. If you don't choose a creature you don't control as a target, no fight will occur.")
        ruling("2021-06-18", "If you choose two creatures as targets with this spell and only one target is legal as the spell resolves, no fight will occur and no damage will be dealt, but you will still proliferate.")
        ruling("2021-06-18", "You don't have to choose every permanent or player that has a counter, only the ones you want to add another counter to. Since “any number” includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2021-06-18", "While proliferating, if you choose a permanent or player with multiple kinds of counters, the permanent or player gets another counter of each kind, not just one kind. This change from the original proliferate rules was introduced in a previous set.")
        ruling("2021-06-18", "To proliferate, you can choose any permanent that has a counter, including ones controlled by opponents, and you can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2021-06-18", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2021-06-18", "If all targets are illegal as Smell Fear tries to resolve, it doesn't resolve and you will not proliferate.")
    }
}
