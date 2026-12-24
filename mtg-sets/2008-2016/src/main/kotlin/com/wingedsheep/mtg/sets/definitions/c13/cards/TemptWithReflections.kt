package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

private const val offerText =
    "Tempting offer — Choose target creature you control. Create a token that's a copy of that " +
        "creature. Each opponent may create a token that's a copy of that creature. For each opponent who " +
        "does, create a token that's a copy of that creature."

val TemptWithReflections = card("Tempt with Reflections") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = offerText

    spell {
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Patterns.Mechanic.temptingOffer(
            offer = Effects.CreateTokenCopyOfTarget(creature),
            description = offerText,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebb0070f-8686-4127-91c3-4f1488e2d995.jpg?1783939680"
        ruling("2013-10-17", "If the copied creature is a token, the tokens created by Tempt with Reflections copy the original characteristics of that token as stated by the effect that put the token onto the battlefield.")
        ruling("2013-10-17", "The tokens copy exactly what was printed on the original creature and nothing else (unless that creature is copying something else or is a token; see below). They don’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2013-10-17", "If the copied creature has {X} in its mana cost, X is considered to be zero.")
        ruling("2013-10-17", "If the creature you control is an illegal target when Tempt with Reflections tries to resolve, it won’t resolve and none of its effects will happen. No copies will be created.")
        ruling("2013-10-17", "Your opponents decide in turn order whether or not they accept the offer, starting with the opponent on your left. Each opponent will know the decisions of previous opponents in turn order when making their decision.")
        ruling("2013-10-17", "After each opponent has decided, the effect happens simultaneously for each one who accepted the offer. Then, the effect happens again for you a number of times equal to the number of opponents who accepted.")
        ruling("2013-10-17", "If the copied creature is copying something else (for example, if the copied creature is a Clone), then the tokens enter the battlefield as whatever that creature copied.")
        ruling("2013-10-17", "If the target creature has an enters-the-battlefield triggered ability, the abilities of all the copies will trigger as Tempt with Reflections resolves. All of those abilities will be put on the stack after Tempt with Reflections finishes resolving. Abilities controlled by the active player will be put on the stack first (in an order of their choice), followed by abilities controlled by each other player in turn order. The last ability to be put on the stack will resolve first, and so on.")
        ruling("2013-10-17", "Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the copied creature will also work.")
    }
}
