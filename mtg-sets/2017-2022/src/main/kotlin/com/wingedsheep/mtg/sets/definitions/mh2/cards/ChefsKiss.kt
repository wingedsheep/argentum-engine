package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ChefsKiss = card("Chef's Kiss") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Gain control of target spell that targets only a single permanent or player. Copy it, then reselect the targets at random for the spell and the copy. The new targets can't be you or a permanent you control."

    spell {
        val x = target(TargetFilter.SpellOnStack.targetsOnly(GameObjectFilter.Permanent, includePlayers = true))
        effect = Effects.Pipeline {
            run(Effects.GainControl(x))
            val copy = copySpell(x)
            run(Effects.ReselectTargetsRandomly(x, excluding = Player.You))
            run(Effects.ReselectTargetsRandomly(copy.asTarget, excluding = Player.You))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Iain McCaig"
        flavorText = "\"Cooked to perfection, of course.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c936ebbd-512a-49a6-ab23-16ac34b4a3a9.jpg?1783926847"
        ruling("2021-06-18", "Chef's Kiss can target any spell that targets a single permanent or player, including a spell you control.")
        ruling("2021-06-18", "Note that Chef's Kiss may make some or all of the targets of a spell illegal. For example, any spell an opponent cast that targets a “creature you control” will be unable to find a new legal target, and its target will remain unchanged. In that case, that part of the spell will do nothing. If that was the spell's only target, that spell will be removed from the stack when it tries to resolve.")
        ruling("2021-06-18", "If there are no legal targets that could be selected, the targets remain unchanged. Note that this may not mean that those targets are illegal as the spell resolves. For example, if an opponent in a two-player game has hexproof and casts Lava Spike targeting you, Chef's Kiss will not be able to change the target. However, this doesn't make you an illegal target, and both the original spell and the copy will still target you and deal 3 damage to you.")
        ruling("2021-06-18", "Neither copying a spell nor reselecting its targets counts as casting a spell.")
        ruling("2021-06-18", "If there are any legal targets that are not you or permanents you control, you must reselect the targets at random.")
        ruling("2021-06-18", "If a spell has multiple instances of the word “target,” but all of them target the same permanent or player, it is a legal target for Chef's Kiss. In that case, a new target will be reselected at random for each instance of the word target in its rules text. The same is true for the copy.")
    }
}
