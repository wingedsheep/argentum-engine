package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FugitiveOfTheJudoon = card("Fugitive of the Judoon") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Create a 1/1 white Human creature token with ward {2} and a 4/4 white Alien Rhino creature " +
        "token.\n" +
        "II — Investigate.\n" +
        "III — You may exile a Human you control and an artifact you control. If you do, search your " +
        "library for a Doctor card, put it onto the battlefield, then shuffle."

    sagaChapter(1) {
        effect = Effects.CreateTokensTogether(Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Human"),
            colors = setOf(Color.WHITE),
            staticAbilities = listOf(GrantWard(WardCost.Mana("{2}"), GroupFilter.source())),
            imageUri = "https://cards.scryfall.io/normal/front/6/5/65b58706-9140-4908-b613-702e607b7d8b.jpg?1783914708"
        ), Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Alien", "Rhino"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/b/2/b28cb34f-04c3-4cb8-9d4c-90c98b11bfe3.jpg?1783914710"
        ))
    }

    sagaChapter(2) {
        effect = Effects.Investigate()
    }

    sagaChapter(3) {
        effect = Effects.Pipeline {
            val human = chooseUpTo(1, gather(GameObjectFilter.Creature.youControl().withSubtype("Human")), useTargetingUI = true)
            ifNotEmpty(human) {
                val artifact = chooseExactly(1, exclude(gather(GameObjectFilter.Artifact.youControl()), human), useTargetingUI = true)
                ifNotEmpty(artifact) {
                    exile(human)
                    exile(artifact)
                    run(Patterns.Library.searchLibrary(
                        GameObjectFilter.Any.withSubtype("Doctor"), destination = SearchDestination.BATTLEFIELD
                    ))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e15f1891-4f80-4c68-8421-8e16ff8d6a6d.jpg?1783914644"
        ruling("2023-10-13", "The last ability can find any card with the Doctor creature type, not just a card with \"Doctor\" in the name.")
    }
}
