package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IraxxaEmpressOfMars = card("Iraxxa, Empress of Mars") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Alien Warrior"
    power = 5
    toughness = 4
    oracleText = "Trample\n" +
        "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end of " +
        "turn.)\n" +
        "Paradox — Whenever you cast a spell from anywhere other than your hand, create a 2/2 red Alien " +
        "Warrior creature token."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true), Effects.ModifyStats(1, 0, EffectTarget.IterationEntity))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Alien", "Warrior"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/a/b/aba581b6-1866-4f5c-9785-98a14ec84ebc.jpg?1783914703"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0861a74a-a4d5-4b9f-8c62-74cdfcc67825.jpg?1783914650"
        ruling("2023-10-13", "An instant or sorcery that counts how many spells you've cast from anywhere other than your hand, such as Surge of Brilliance, counts itself if it was cast from a zone other than your hand.")
        ruling("2023-10-13", "A triggered ability that triggers when a spell is cast from anywhere other than your hand, such as that of The Thirteenth Doctor, functions only on the battlefield, so it doesn't trigger when you cast that spell from a zone other than your hand.")
        ruling("2023-10-13", "Paradox abilities count any spells cast from zones other than your hand. These are usually spells cast from exile, the graveyard, or the command zone. They also count spells cast from outside the game, such as spells cast with Wish or Garth One-Eye's ability.")
        ruling("2023-10-13", "If a spell or ability allows you to copy a spell on the stack but doesn't specify that the spell is cast, that spell wasn't cast and won't be counted by paradox abilities. However, if a spell or ability allows you to cast a copy of a spell, that spell will be counted for paradox abilities.")
    }
}
