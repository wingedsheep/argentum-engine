package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BasimIbnIshaq = card("Basim Ibn Ishaq") {
    manaCost = "{U}{B}"
    colorIdentity = "BU"
    typeLine = "Legendary Creature — Human Assassin"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a historic spell, draw a card. Basim Ibn Ishaq can't be blocked this turn. This ability triggers only once each turn. (Artifacts, legendaries, and Sagas are historic.)\n" +
        "Whenever Basim Ibn Ishaq deals combat damage to a player, put a +1/+1 counter on it."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Historic)
        oncePerTurn = true
        effect = Effects.DrawCards(1) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "JB Casacop"
        flavorText = "Haunted by memories he never had, of a family that was never his."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8aa19c1-4e87-4f42-814c-490e75565f6e.jpg?1783910974"
        ruling("2024-07-05", "A card, spell, or permanent is historic if it has the legendary supertype, the artifact card type, or the Saga subtype. Having two of those qualities doesn’t make an object more historic than another or provide an additional bonus—an object either is historic or it isn’t.")
        ruling("2024-07-05", "Some abilities trigger “whenever you cast a historic spell.” Such an ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
        ruling("2024-07-05", "Lands are never cast, so abilities that trigger “whenever you cast a historic spell” won’t trigger if you play a legendary land. They also won’t trigger if a card on the battlefield transforms into a card with the legendary supertype, the artifact card type, or the Saga subtype.")
        ruling("2024-07-05", "An ability that triggers “whenever you cast a historic spell” doesn’t trigger if a historic card is put onto the battlefield without being cast.")
    }
}
