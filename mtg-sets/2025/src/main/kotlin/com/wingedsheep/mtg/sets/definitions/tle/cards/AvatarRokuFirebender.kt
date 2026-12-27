package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AvatarRokuFirebender = card("Avatar Roku, Firebender") {
    manaCost = "{3}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Avatar"
    power = 6
    toughness = 6
    oracleText = "Whenever a player attacks, add six {R}. Until end of combat, you don't lose this mana as steps end.\n" +
        "{R}{R}{R}: Target creature gets +3/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacks()
        effect = Effects.AddMana(Color.RED, 6, expiry = ManaExpiry.END_OF_COMBAT)
    }

    activatedAbility {
        cost = Costs.Mana("{R}{R}{R}")
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 0, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "112"
        artist = "Toni Infante"
        flavorText = "\"Make sense of our past, Aang, and you will bring peace, and restore balance to the world.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1fced2b-eba2-4e70-8f1c-6d3c973b6a8d.jpg?1783904824"
    }
}
