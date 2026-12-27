package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val AyaOfAlexandria = card("Aya of Alexandria") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Legendary Creature — Human Assassin"
    power = 4
    toughness = 3
    oracleText = "Menace, lifelink\n" +
        "Whenever a historic creature you control deals combat damage to a player, create a 1/1 black Assassin creature token with menace. (Artifacts, legendaries, and Sagas are historic.)"

    keywords(Keyword.MENACE, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl() and GameObjectFilter.Historic).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(1, 1, setOf(Color.BLACK), setOf("Assassin"), keywords = setOf(Keyword.MENACE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "JB Casacop"
        flavorText = "\". . . and our blades shall never tire.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80bd1928-18ec-4f55-acd8-9a62f9869fff.jpg?1783910972"
        ruling("2024-07-05", "Some abilities trigger “whenever you cast a historic spell.” Such an ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
        ruling("2024-07-05", "An ability that triggers “whenever you cast a historic spell” doesn’t trigger if a historic card is put onto the battlefield without being cast.")
        ruling("2024-07-05", "A card, spell, or permanent is historic if it has the legendary supertype, the artifact card type, or the Saga subtype. Having two of those qualities doesn’t make an object more historic than another or provide an additional bonus—an object either is historic or it isn’t.")
        ruling("2024-07-05", "Lands are never cast, so abilities that trigger “whenever you cast a historic spell” won’t trigger if you play a legendary land. They also won’t trigger if a card on the battlefield transforms into a card with the legendary supertype, the artifact card type, or the Saga subtype.")
    }
}
