package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImmortusMasterOfEternity = card("Immortus, Master of Eternity") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Hero Villain"
    power = 2
    toughness = 2
    oracleText = "{T}: Add {U} for each card you've drawn this turn. Spend this mana only to cast noncreature spells.\n" +
        "Power-up — {5}{U}{U}: Each player shuffles their hand and graveyard into their library, then " +
        "draws seven cards. Put a +1/+1 counter on Immortus. (Activate each power-up ability only once. " +
        "Reduce the cost by his mana cost if he entered this turn.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(
            Color.BLUE, DynamicAmounts.cardsDrawnThisTurn(Player.You),
            restriction = ManaRestriction.CardTypeSpellsOrAbilitiesOnly(CardType.CREATURE, negated = true)
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{5}{U}{U}")
        effect = Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
            val cards = gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), Player.You))
            move(cards, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
        }) then Effects.ForEachPlayer(Player.Each, Effects.DrawCards(7)) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "623"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8bd16f1-f8f2-44d2-a737-40f08a4cff3f.jpg?1783903073"
    }
}
