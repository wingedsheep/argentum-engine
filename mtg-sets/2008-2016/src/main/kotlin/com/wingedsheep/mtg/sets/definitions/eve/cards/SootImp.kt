package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Soot Imp — Eventide #43
 * {1}{B}{B} · Creature — Imp · 1/1 · Uncommon
 *
 * Flying
 * Whenever a player casts a nonblack spell, that player loses 1 life.
 *
 * "That player" is the caster, bound by the any-player casts trigger as
 * [Player.TriggeringPlayer] (Oppression's binding) — so it hits you too. A black hybrid spell is
 * black, so `notColor(BLACK)` correctly skips it.
 */
val SootImp = card("Soot Imp") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp"
    power = 1
    toughness = 1
    oracleText = "Flying\nWhenever a player casts a nonblack spell, that player loses 1 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.notColor(Color.BLACK))
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "Whenever a player casts a nonblack spell, that player loses 1 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "Jesper Ejsing"
        flavorText = "\"If one gets in your chimney, you're going to need a long wick and a barrel of " +
            "bangstuff to get it out.\"\n—Hob Heddil"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85f50d1d-5694-4701-9755-a9d1e6dfae29.jpg?1783942686"
        ruling("2008-08-01", "This ability affects all players, including you.")
        ruling("2008-08-01", "A hybrid spell that's black and another color is *not* a nonblack spell. Since it's black, it can't be nonblack!")
    }
}
