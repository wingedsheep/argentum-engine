package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheEleventhHour = card("The Eleventh Hour") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Search your library for a Doctor card, reveal it, put it into your hand, then shuffle.\n" +
        "II — Create a Food token and a 1/1 white Human creature token with \"Doctor spells you cast cost " +
        "{1} less to cast.\"\n" +
        "III — Create a token that's a copy of target creature, except it's a legendary Alien named " +
        "Prisoner Zero."

    sagaChapter(1) {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Any.withSubtype("Doctor"), reveal = true)
    }

    sagaChapter(2) {
        effect = Effects.CreateFood() then Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Human"),
            colors = setOf(Color.WHITE),
            staticAbilities = listOf(ModifySpellCost(SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype("Doctor")), CostModification.ReduceGeneric(1))),
            imageUri = "https://cards.scryfall.io/normal/front/3/0/30fe939f-c680-403f-a5be-0f0cca020ef2.jpg?1783914709"
        )
    }

    sagaChapter(3) {
        val t = target(TargetFilter.Creature)
        effect = Effects.CreateTokenCopyOfTarget(t,
            exceptions = CopyExceptions(
                nameOverride = "Prisoner Zero",
                addedSupertypes = setOf(Supertype.LEGENDARY),
                overrideSubtypes = setOf(Subtype("Alien"))
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac5c90a9-697a-4bff-a738-0cebfb238bff.jpg?1783914670"
        ruling("2023-10-13", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2023-10-13", "The Eleventh Hour's first ability can find any card with the Doctor creature type, not cards with the word \"Doctor\" in the name.")
        ruling("2023-10-13", "The same is true for reducing the cost of Doctor spells.")
        ruling("2023-10-13", "Except for its name and types, the token copies exactly what was printed on the original creature and nothing else (unless that permanent is copying something else or it is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, and so on.")
        ruling("2023-10-13", "The token will still have any card types it normally has, such as creature or artifact, but it will lose any non-Alien subtypes it has, such as Human or Vehicle.")
        ruling("2023-10-13", "If the copied creature is a token, the new token that's created copies the original characteristics of that token as stated by the effect that created that token, with the exceptions noted above.")
        ruling("2023-10-13", "If the copied creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2023-10-13", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied, with the exceptions noted above.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
    }
}
