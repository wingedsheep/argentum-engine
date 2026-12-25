package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSupertype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CacophonyUnleashed = card("Cacophony Unleashed") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, if you cast it, destroy all nonenchantment creatures.\n" +
        "Whenever this enchantment or another enchantment you control enters, until end of turn, this " +
        "enchantment becomes a legendary 6/6 Nightmare God creature with menace and deathtouch. It's still " +
        "an enchantment."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        effect = Effects.DestroyAll(GameObjectFilter.Creature.withCardPredicate(CardPredicate.Not(CardPredicate.IsEnchantment)))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
        effect = Effects.BecomeCreature(
            power = 6, toughness = 6,
            creatureTypes = setOf("Nightmare", "God"),
            keywords = setOf(Keyword.MENACE, Keyword.DEATHTOUCH)
        ) then Effects.GrantStaticAbility(
            GrantSupertype("Legendary", GroupFilter.source()), EffectTarget.Self, gainsAbility = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "730"
        artist = "Deruchenko Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/908d9aa5-818c-4651-b135-cc6d1983ad99.jpg?1783915482"
        ruling("2023-07-28", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2023-07-28", "You can't cast an Aura with \"enchant creature\" targeting Cacophony Unleashed unless it's already a creature before you cast that Aura.  When Cacophony Unleashed stops being a creature, any such auras will be put into their owners' graveyards.")
    }
}
