package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeraldOfAmity = card("Herald of Amity") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, exile the top eight cards of your library. You may cast an Aura spell " +
        "from among them without paying its mana cost. Then put the rest on the bottom of your library in " +
        "a random order.\n" +
        "Whenever this creature attacks, it gets +X/+X until end of turn, where X is the number of Auras " +
        "you control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = moveTracked(gather(CardSource.TopOfLibrary(8)), CardDestination.ToZone(Zone.EXILE))
            castOneForFree(cards, GameObjectFilter.Enchantment.withSubtype("Aura"))
            toLibraryBottom(filter(cards, GameObjectFilter.Any.currentlyIn(Zone.EXILE)), order = CardOrder.Random)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val auras = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Enchantment.withSubtype("Aura")).count()
        effect = Effects.ModifyStats(auras, auras, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Xabi Gaztelua"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a36fe06-225f-44c6-b608-452344e3585a.jpg?1783903864"
        ruling("2026-03-20", "If the exiled Aura has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2026-03-20", "The value of X is calculated at the time Herald of Amity's last ability resolves.")
        ruling("2026-03-20", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, you must pay those to cast the spell.")
        ruling("2026-03-20", "You cast the spell while Herald of Amity's second ability is resolving and still on the stack. You can't wait to cast it later in the turn. Timing restrictions based on the card's types are ignored.")
    }
}
