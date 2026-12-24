package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WeepingAngel = card("Weeping Angel") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Artifact Creature — Alien Angel"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "First strike, vigilance\n" +
        "Whenever an opponent casts a creature spell, this creature isn't a creature until end of turn.\n" +
        "If this creature would deal combat damage to a creature, prevent that damage and that creature's " +
        "owner shuffles it into their library."

    keywords(Keyword.FLASH, Keyword.FIRST_STRIKE, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        effect = Effects.GrantStaticAbility(
            RemoveCardType("CREATURE", GroupFilter.source()), EffectTarget.Self, gainsAbility = false
        )
    }

    replacementEffect(PreventDamage(
        appliesTo = EventPattern.DamageEvent(
            source = GameObjectFilter.Any.sourceItself(),
            recipient = Recipient.Object(GameObjectFilter.Creature),
            damageType = DamageType.Combat
        ),
        onPrevented = Effects.ShuffleIntoLibrary(EffectTarget.TriggeringEntity)
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "168"
        artist = "Anato Finnstark"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0fd7b66-28f1-407b-bd60-6bcc577288cb.jpg?1783914619"
        ruling("2023-10-13", "If an opponent casts a creature spell with flash while Weeping Angel is attacking or blocking, it is removed from combat because it stops being a creature. However, any creatures that it was blocking are still considered blocked.")
        ruling("2023-10-13", "Damage that is prevented never occurs, so any triggered abilities that trigger due to combat damage that would have been dealt by Weeping Angel won't trigger.")
        ruling("2023-10-13", "As the first triggered ability of Weeping Angel resolves, it continues to be an artifact but will stop being both an Alien and an Angel until it becomes a creature again. It's just a statue, how dangerous could it be?")
    }
}
