package com.wingedsheep.mtg.sets.definitions.msh.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The Thing, Ben Grimm — Marvel Super Heroes #190 (uncommon)
 * {5}{G} · Legendary Creature — Human Hero · 7/7
 *
 * Trample
 * Whenever one or more Heroes you control deal damage to a player, put two +1/+1 counters on
 * The Thing.
 *
 * Implementation notes:
 * - This is a **source-side** damage trigger: the observed object is the damage *source* (a Hero
 *   you control), not the recipient. That is `Triggers.<subject>.dealsDamage(to, damageType, requireExcess, batch, requires)` with a `sourceFilter` of
 *   `Any.withSubtype(HERO).youControl()` and `recipient = Recipient.AnyPlayer`, on
 *   [TriggerBinding.ANY] so every Hero you control is watched — The Thing is itself a Hero, so its
 *   own damage counts. The filter is deliberately *not* narrowed to creatures: a bare tribal noun
 *   means any permanent with that creature type, and a noncreature Hero permanent (an animated-off
 *   Vehicle, a Hero enchantment) can still deal noncombat damage.
 * - `batch = true` gives the printed "one or more … deal damage" wording (CR 603.2c): three Heroes
 *   connecting with one player in the same combat damage step is one trigger, not three; two players
 *   damaged at once are two triggers.
 * - `DamageType.Any` (the default) is deliberate. The printed text is not combat-restricted, so a
 *   Hero pinging a player with an activated ability triggers it too; the combat-only
 *   `OneOrMoreDealCombatDamageToPlayerEvent` sugar would silently drop that half of the card.
 * - The auto-generated trigger text for a `dealsDamage` pattern is written from the recipient's
 *   side ("whenever … is dealt damage"), which reads backwards here, so the ability carries an
 *   explicit [description].
 */
val TheThingBenGrimm = card("The Thing, Ben Grimm") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Hero"
    power = 7
    toughness = 7
    oracleText = "Trample\n" +
        "Whenever one or more Heroes you control deal damage to a player, put two +1/+1 counters " +
        "on The Thing."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.withSubtype(Subtype.HERO).youControl()).dealsDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
        description = "Whenever one or more Heroes you control deal damage to a player, put two " +
            "+1/+1 counters on The Thing."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "190"
        artist = "Gintas Galvanauskas"
        flavorText = "\"Don't worry, pal! Soon all yer problems'll be over, 'cause it's " +
            "clobberin' time!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f1933a8-046f-471a-afcf-cfb08ca0d239.jpg?1783902911"
    }
}
