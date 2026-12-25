package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NanogeneConversion = card("Nanogene Conversion") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose target creature you control. Each other creature becomes a copy of that creature until end " +
        "of turn, except it isn't legendary."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.EachPermanentBecomesCopyOfTarget(t, filter = GroupFilter.AllCreatures, duration = Duration.EndOfTurn, excludeTarget = true, exceptions = CopyExceptions(removedSupertypes = setOf(Supertype.LEGENDARY)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Miklós Ligeti"
        flavorText = "\"Are you my mummy?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81aa8dbd-ae18-4d62-a721-94afcb12bf27.jpg?1783914668"
        ruling("2023-10-13", "As the turn ends, the other creatures revert to what they were before. If two Nanogene Conversions are cast on the same turn, they'll both wear off at the same time.")
        ruling("2023-10-13", "If the targeted creature is itself copying a creature, each other creature will become whatever it's copying, as modified by that copy effect.")
        ruling("2023-10-13", "This effect can cause each other creature to stop being a creature. For example, if you target an animated Vehicle, only the printed wording will be copied—the crew effect that is making it a creature until end of turn won't be copied. Each other creature will become an unanimated copy of that Vehicle.")
        ruling("2023-10-13", "If the targeted creature is a token, each other creature copies the original characteristics of that token as stated by the effect that created the token. Those creatures don't become tokens.")
        ruling("2023-10-13", "Non-copy effects that have already applied to the other creatures will continue to apply to them. For example, if Giant Growth had given one of them +3/+3 earlier in the turn, then Nanogene Conversion made it a copy of Bear Cub, it will be a 5/5 Bear Cub.")
        ruling("2023-10-13", "Each other creature copies the printed values of the targeted creature, except that they aren't legendary. They won't copy other effects that have changed the targeted creature's power, toughness, types, color, or so on. They also won't copy counters on the targeted creature (they'll each just retain the counters they already have).")
    }
}
