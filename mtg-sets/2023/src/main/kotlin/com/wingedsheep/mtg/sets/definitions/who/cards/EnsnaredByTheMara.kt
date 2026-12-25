package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnsnaredByTheMara = card("Ensnared by the Mara") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each opponent faces a villainous choice — They exile cards from the top of their library until " +
        "they exile a nonland card, then you may cast that card without paying its mana cost, or that " +
        "player exiles the top four cards of their library and Ensnared by the Mara deals damage equal to " +
        "the total mana value of those exiled cards to that player."

    spell {
        effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.VillainousChoice(listOf(
            EffectChoice("Offer a free spell", Effects.Pipeline {
                val (spell, cards) = gatherUntilMatch(GameObjectFilter.Nonland)
                exile(cards)
                castOneForFree(spell, caster = Chooser.SourceController)
            }),
            EffectChoice("Exile four cards and take damage", Effects.Pipeline {
                val cards = gather(CardSource.TopOfLibrary(4))
                exile(cards)
                run(Effects.DealDamage(DynamicAmounts.manaValueSumOf(cards), EffectTarget.Controller))
            })
        ), player = EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11454c82-3f1d-4456-8857-0dcb01d34298.jpg?1783914651"
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "The opponent chooses whether to exile cards from the top of their library until they exile a nonland card or to exile the top four cards of their library. They don't choose whether you cast the cards exiled by the first option.")
    }
}
