package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Admonition Angel
 * {3}{W}{W}{W}
 * Creature — Angel
 * 6/6
 * Flying
 * Landfall — Whenever a land you control enters, you may exile target nonland permanent other than
 * this creature.
 * When this creature leaves the battlefield, return all cards exiled with it to the battlefield under
 * their owners' control.
 *
 * [com.wingedsheep.mtg.sets.definitions.lrw.cards.OblivionRing]'s two-trigger shape on a landfall
 * trigger: each resolution of [Effects.ExileUntilLeaves] appends to the Angel's linked-exile pile, and
 * the separate leaves trigger returns the whole pile. Keeping them separate honours the 2010-03-01
 * ruling — if the Angel leaves before a landfall trigger resolves, the return resolves first and the
 * landfall exile is then permanent.
 */
val AdmonitionAngel = card("Admonition Angel") {
    manaCost = "{3}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Landfall — Whenever a land you control enters, you may exile target nonland permanent other than this creature.\n" +
        "When this creature leaves the battlefield, return all cards exiled with it to the battlefield under their owners' control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        optional = true
        val exiled = target(TargetFilter.OtherNonlandPermanent)
        effect = Effects.ExileUntilLeaves(exiled)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5feddbd0-3d29-4428-b70d-107c1e26930d.jpg?1783942069"
        ruling(
            "2010-03-01",
            "Admonition Angel's landfall ability and its last ability are linked. The last ability refers only " +
                "to cards exiled with its landfall ability."
        )
        ruling(
            "2010-03-01",
            "If Admonition Angel's landfall ability triggers, but the Angel leaves the battlefield before it " +
                "resolves, its last ability will trigger and resolve first. All previously exiled cards will be " +
                "returned to the battlefield. Then the landfall ability will resolve and exile the targeted " +
                "permanent forever."
        )
    }
}
