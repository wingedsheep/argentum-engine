package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val InkTreaderNephilim = card("Ink-Treader Nephilim") {
    manaCost = "{R}{G}{W}{U}"
    colorIdentity = "WURG"
    typeLine = "Creature — Nephilim"
    power = 3
    toughness = 3
    oracleText = "Whenever a player casts an instant or sorcery spell, if that spell targets only this creature, copy the spell for each other creature that spell could target. Each copy targets a different one of those creatures."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.InstantOrSorcery)
        interveningIf = Conditions.TriggeringSpellMatches(
            GameObjectFilter.Any.targetsOnly(GameObjectFilter.Permanent.sourceItself())
        )
        effect = Effects.CopyForEachOtherPossibleTarget(
            candidates = GameObjectFilter.Creature,
            targetingPlayer = Player.TriggeringPlayer,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Christopher Moeller"
        flavorText = "When it awoke, the mirrors of the world reflected only darkness."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d29bb432-1ca6-4305-b6d3-d7afe06c6c69.jpg"
        ruling("2006-02-01", "Ink-Treader Nephilim's ability will trigger off a spell with multiple targets if all of those targets are Ink-Treader Nephilim. For example, Seeds of Strength cast with Ink-Treader Nephilim as each of the three targets will cause the ability to trigger.")
        ruling("2006-02-01", "Ink-Treader Nephilim's ability is mandatory and will create a copy targeting each possible creature whether you want it to or not. You control all the copies of the spell (even if you didn't control the original spell), so you choose the order to put them on the stack.")
        ruling("2006-02-01", "Even though you control the copies, the ability cares about who cast the original spell when determining which other creatures that spell could target. If the original spell has a targeting restriction that refers to \"an opponent,\" the copies will see that from the perspective of the original spell's controller. For example, if your opponent casts a spell that says \"Destroy target creature an opponent controls\" targeting your Ink-Treader Nephilim, its ability will create a copy for each other creature the original spell could target: the rest of your creatures. However, since you control the copies, all the copies won't resolve for having illegal targets.")
    }
}
