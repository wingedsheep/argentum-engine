package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

val SakashimaOfAThousandFaces = card("Sakashima of a Thousand Faces") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 1
    oracleText = "You may have Sakashima enter as a copy of another creature you control, except it has Sakashima's " +
        "other abilities.\n" +
        "The \"legend rule\" doesn't apply to permanents you control.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    val exemption = LegendRuleDoesNotApplyTo(GameObjectFilter.Permanent)

    staticAbility {
        ability = exemption
    }

    replacementEffect(
        EntersAsCopy(
            copyFilter = GameObjectFilter.Creature.youControl().notSourceItself(),
            exceptions = CopyExceptions(addedStaticAbilities = listOf(exemption)),
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "89"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/714c3a1f-7b30-4ed8-8f38-6176758741fb.jpg?1783928853"
        ruling("2020-11-10", "Sakashima of a Thousand Faces copies exactly what was printed on the original creature (unless that creature is copying something else or is a token; see below), except that it also has Sakashima's other abilities. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on. Most notably, if it copies a creature that's not normally a creature, it won't be a creature.")
        ruling("2020-11-10", "If the chosen creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2020-11-10", "If another creature becomes a copy of Sakashima, that creature also has Sakashima's other abilities.")
        ruling("2020-11-10", "If Sakashima is your commander, it remains your commander even if it's copying another creature. If Sakashima is not your commander, it remains not your commander even if it's copying your commander.")
        ruling("2020-11-10", "The \"legend rule\" is the rule that states that if a player controls two or more legendary permanents with the same name, that player chooses one of them, and the rest are put into their owners' graveyards. (704.5j at the time of this document's creation for those of you scoring at home.)")
        ruling("2020-11-10", "If you control more than one legendary permanent with the same name and the \"legend rule\" begins applying again (perhaps because Sakashima of a Thousand Faces leaves the battlefield), you'll immediately have to comply with the rule and put all but one of those permanents into the graveyard.")
        ruling("2020-11-10", "If the chosen creature is copying something else, then Sakashima enters the battlefield as whatever the chosen creature copied.")
        ruling("2020-11-10", "If Sakashima somehow enters the battlefield at the same time as another creature, it can't become a copy of that creature. You may choose only a creature that's already on the battlefield.")
        ruling("2020-11-10", "Any enters-the-battlefield abilities of the copied creature will trigger when Sakashima enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2020-11-10", "While the \"legend rule\" doesn't apply to permanents you control, you can control any number of legendary permanents with the same name and none of them will be put into the graveyard.")
        ruling("2020-11-10", "If the chosen creature is a token, Sakashima copies the original characteristics of that token as stated by the effect that put that token onto the battlefield. Sakashima doesn't become a token in this case.")
        ruling("2025-06-06", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2025-06-06", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2025-06-06", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2025-06-06", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2025-06-06", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2025-06-06", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Bruse Tarl and Ishai are your commanders, your deck may contain cards with red, white, and/or blue in their color identity, but not cards with green or black.")
        ruling("2025-06-06", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
    }
}
